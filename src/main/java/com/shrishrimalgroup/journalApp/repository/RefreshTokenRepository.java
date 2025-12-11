package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.RefreshToken;
import com.shrishrimalgroup.journalApp.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends MongoRepository<RefreshToken, String> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
}
