package com.backend.oauth.handlers;

import com.backend.oauth.models.User;
import com.backend.oauth.services.JwtService;
import com.backend.oauth.services.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuthSuccessCallbackHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String photoUrl = oAuth2User.getAttribute("picture");
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPhoto(photoUrl);

        if(userService.findByEmail(email).isPresent()){
            System.out.println(name+ " is trying to login");
        }else{
            System.out.println(name + " is signing in for the first time");
        }
        user = userService.saveUser(user);

        String token = jwtService.generateToken(user);

        //similarly generate 1 refresh token
        // jwt_token/access_token -> it will have shorter expiry time as compared to refresh_token
        //refresh_token will have longer time

        //save the refresh_token in db
        //also save refresh_token along with another cookie

        Cookie cookie = new Cookie("jwt_token", token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        response.addCookie(cookie);

        getRedirectStrategy().sendRedirect(request, response, "/secured");


    }
}
