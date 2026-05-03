package com.nbtravel.application.interfaces;

import com.nbtravel.domain.aggregates.User;

public interface TokenGenerator {

    /** Generate access token từ User domain object */
    String generate(User user);

    /** Trả về thời gian hết hạn tính bằng milliseconds */
    long getExpirationMs();
}