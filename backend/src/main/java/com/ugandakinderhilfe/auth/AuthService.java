package com.ugandakinderhilfe.auth;

import com.ugandakinderhilfe.auth.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService implements UserDetailsService {

    private final BenutzerRepository benutzerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            BenutzerRepository benutzerRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            @Lazy AuthenticationManager authenticationManager) {
        this.benutzerRepository = benutzerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return benutzerRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden: " + username));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPasswort()
                )
        );

        Benutzer benutzer = benutzerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));

        String accessToken = jwtTokenProvider.generateToken(benutzer);
        String refreshToken = jwtTokenProvider.generateRefreshToken(benutzer);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .benutzer(mapToBenutzerResponse(benutzer))
                .build();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (benutzerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("E-Mail-Adresse bereits vergeben");
        }

        Benutzer benutzer = Benutzer.builder()
                .email(request.getEmail())
                .passwort(passwordEncoder.encode(request.getPasswort()))
                .vorname(request.getVorname())
                .nachname(request.getNachname())
                .rolle(request.getRolle() != null ? request.getRolle() : Benutzer.Rolle.MITARBEITER)
                .aktiv(true)
                .build();

        benutzerRepository.save(benutzer);

        String accessToken = jwtTokenProvider.generateToken(benutzer);
        String refreshToken = jwtTokenProvider.generateRefreshToken(benutzer);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .benutzer(mapToBenutzerResponse(benutzer))
                .build();
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("Ungültiger Refresh Token");
        }

        String email = jwtTokenProvider.extractUsername(refreshToken);
        Benutzer benutzer = benutzerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));

        String newAccessToken = jwtTokenProvider.generateToken(benutzer);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(benutzer);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .benutzer(mapToBenutzerResponse(benutzer))
                .build();
    }

    public BenutzerResponse getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Benutzer benutzer = benutzerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));
        return mapToBenutzerResponse(benutzer);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Benutzer benutzer = benutzerRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden"));

        if (!passwordEncoder.matches(request.getAltesPasswort(), benutzer.getPasswort())) {
            throw new IllegalArgumentException("Aktuelles Passwort ist falsch");
        }

        benutzer.setPasswort(passwordEncoder.encode(request.getNeuesPasswort()));
        benutzerRepository.save(benutzer);
    }

    private BenutzerResponse mapToBenutzerResponse(Benutzer benutzer) {
        return BenutzerResponse.builder()
                .id(benutzer.getId())
                .email(benutzer.getEmail())
                .vorname(benutzer.getVorname())
                .nachname(benutzer.getNachname())
                .rolle(benutzer.getRolle().name())
                .aktiv(benutzer.isAktiv())
                .build();
    }
}
