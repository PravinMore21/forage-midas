package com.jpmc.midascore;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.service.IncentiveService;

import java.math.BigDecimal;

@Service
public class KafkaConsumer {

    private final UserRepository userRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final IncentiveService incentiveService; // ✅ NEW

    public KafkaConsumer(UserRepository userRepository,
                         TransactionRecordRepository transactionRecordRepository,
                         IncentiveService incentiveService) { // ✅ inject IncentiveService
        this.userRepository = userRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.incentiveService = incentiveService;
    }

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-core-group")
    @Transactional
    public void listen(Transaction transaction) {
        System.out.println("📩 Received transaction: " + transaction);

        // 1️⃣ Fetch sender and recipient
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());

        if (sender == null || recipient == null) {
            System.out.println("❌ Invalid sender or recipient — transaction ignored");
            return;
        }

        // 2️⃣ Convert to BigDecimal
        BigDecimal amount = BigDecimal.valueOf(transaction.getAmount());

        // 3️⃣ Check sender balance
        if (BigDecimal.valueOf(sender.getBalance()).compareTo(amount) < 0) {
            System.out.println("❌ Insufficient balance for sender: " + sender.getName());
            return;
        }

        // 4️⃣ Deduct amount from sender
        sender.setBalance((float) (sender.getBalance() - amount.doubleValue()));

        // 5️⃣ 🚀 Call Incentives API
        BigDecimal incentiveAmount = incentiveService.getIncentive(transaction);
        System.out.println("🎁 Incentive received: " + incentiveAmount);

        // 6️⃣ Add (amount + incentive) to recipient
        recipient.setBalance((float) (
                recipient.getBalance() + amount.doubleValue() + incentiveAmount.doubleValue()
        ));

        // 7️⃣ Save transaction record
        TransactionRecord record = new TransactionRecord(sender, recipient, amount);
        record.setIncentive(incentiveAmount);
        transactionRecordRepository.save(record);

        // 8️⃣ Save updated users
        userRepository.save(sender);
        userRepository.save(recipient);

        UserRecord wilbur = userRepository.findByName("wilbur");
        System.out.println("Wilbur's final balance: " + wilbur.getBalance());


        System.out.println("✅ Transaction processed successfully");
    }
}
