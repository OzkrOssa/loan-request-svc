package co.com.crediya.model.userserviceclient;

import co.com.crediya.model.user.User;
import reactor.core.publisher.Mono;

public interface IUserServiceClient {
    Mono<User> getUserByEmail(String email);
}