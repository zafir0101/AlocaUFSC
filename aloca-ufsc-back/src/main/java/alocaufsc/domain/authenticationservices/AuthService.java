package alocaufsc.domain.authenticationservices;

import alocaufsc.domain.entities.User;
import alocaufsc.entrypoint.DTO.*;
import alocaufsc.technicalservices.persistence.FacadeDbRest;
import alocaufsc.technicalservices.security.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

import static alocaufsc.domain.mappers.UserMapper.toEntity;

@Service
public class AuthService {

    private final FacadeDbRest facadeDbRest;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(FacadeDbRest facadeDbRest, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.facadeDbRest = facadeDbRest;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(UserDto userDto) {
        if (facadeDbRest.existsByEmail(userDto.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        User user = toEntity(userDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        facadeDbRest.saveUser(user);

        return generateTokens(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = facadeDbRest.findUserByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Usuário ou senha inválidos."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }

        return generateTokens(user);
    }

    public AuthResponse getNewAccessToken(RefreshTokenRequest request) throws IllegalArgumentException {
        String email = jwtService.extractSubject(request.refreshToken());
        String accessToken = jwtService.generateToken(email, false);

        User user = facadeDbRest.findUserByEmail(email).orElseThrow(() -> new NoSuchElementException("Email não cadastrado."));

        return new AuthResponse(
                accessToken,
                request.refreshToken(),
                user.getEntity().name(),
                user.getFullName()
        );
    }

    private AuthResponse generateTokens(User user) {
        String accessToken = jwtService.generateToken(user.getEmail(), false);
        String refreshToken = jwtService.generateToken(user.getEmail(), true);

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getEntity().name(),
                user.getFullName()
        );
    }
}