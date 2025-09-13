package com.shrishrimalgroup.journalApp.repository;

import com.shrishrimalgroup.journalApp.entity.User;

public interface UserRepositoryCustom {
    User findByUsernameOrEmail(String input);
}
