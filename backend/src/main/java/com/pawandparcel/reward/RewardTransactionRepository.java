package com.pawandparcel.reward;

import com.pawandparcel.customer.Customer;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pawandparcel.reward.RewardTransaction;

import java.util.List;

public interface RewardTransactionRepository extends JpaRepository<RewardTransaction, Long> {
    List<RewardTransaction> findByCustomerOrderByCreatedAtDesc(Customer customer);

}
