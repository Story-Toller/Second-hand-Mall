package com.alex.shopping.service;

import com.alex.shopping.pojo.User;
import com.alex.shopping.response.Result;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;

public interface UserService {

    void createCaptcha(String captchaKey, HttpServletResponse response) throws IOException;

    Result login(User user, String code, String captchaKey, HttpServletResponse response);

    Result register(String code, User user);

    Result sendEmail(String email, HttpServletRequest request);

    User getLoginUser();

    Result exit();

    Result listUsers(int page, int size, String userName, String email);

    Result banUserByEmail(String email);

    Result removeBanUserByEmail(String email);

    Result resetPassword(String email);

    Result checkToken();
    User getUserByEmail(String email);

    boolean isBuyerLogin();

    boolean isBusinessLogin();

    boolean isAdminLogin();

    Result getBusinessIndex();

    Result getAdminIndex();

    Result buyerStatistic(Date start, Date end);

    Result busniessStatistic(Date start, Date end);

    Result busniessStatisticToProduct(Date start, Date end);

    Result getUserForLogin();

    Result updateUser(User user);

    void init();

    Result deposit(BigDecimal depositNumber);

    Result updatePassword(String password);
}
