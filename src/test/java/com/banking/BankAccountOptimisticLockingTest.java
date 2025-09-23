package com.banking;


import com.banking.model.Account;
import com.banking.repository.AccountRepository;
import com.banking.service.BankingService;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BankAccountOptimisticLockingTest {

    @Autowired
    private BankingService bankingService;


    @BeforeEach
    void setup() {
        Account a123 = new Account("A1000", new BigDecimal(1000));
        bankingService.saveAccount(a123);
    }

    @Test
    void testConcurrentWithdrawalsWithOptimisticLocking() throws InterruptedException {
        int threads = 5;
        Long accountId = bankingService.getAccountByNumber("A1000").getAccountId();
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    latch.await(); // wait until all threads are ready

                    // simulate withdraw in new transaction
                    try {
                        bankingService.withdrawal(accountId,new BigDecimal(200));

                        System.out.println(Thread.currentThread().getName() +
                                " SUCCESS: withdrew 200");
                    } catch (OptimisticLockException e) {
                        System.out.println(Thread.currentThread().getName() +
                                " FAILED: Optimistic lock exception");
                    }
                    catch (ObjectOptimisticLockingFailureException e) {
                        System.out.println(Thread.currentThread().getName() +
                                " FAILED: Object Optimistic lock exception");
                    }

                } catch (Exception e) {
                    System.out.println(Thread.currentThread().getName() +
                            " FAILED: exception :"+e.getMessage());
                } finally {
                    done.countDown();
                }
            });
        }

        latch.countDown(); // release all threads
        done.await();
        executor.shutdown();

        // Reload final balance from DB
        Account finalAcc = bankingService.getAccountById(accountId);
        System.out.println("Final Balance: " + finalAcc.getAmount());

        // Only one thread should succeed withdrawing (balance = 800)
        // Others should fail due to OptimisticLockException
        assertThat(finalAcc.getAmount().doubleValue()).isGreaterThanOrEqualTo(800);
    }
}

