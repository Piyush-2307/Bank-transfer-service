package com.banking.transaction.generator;

import com.banking.transaction.dto.transfer.CreateTransferRequest;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class RequestFingerprintGenerator {

    public String generator(CreateTransferRequest request){

        String canonical = request.sourceAccount()
                + "|"
                + request.destinationAccount()
                + "|"
                + request.amount().setScale(2, RoundingMode.UNNECESSARY);

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(canonical.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        }catch (NoSuchAlgorithmException e){
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
