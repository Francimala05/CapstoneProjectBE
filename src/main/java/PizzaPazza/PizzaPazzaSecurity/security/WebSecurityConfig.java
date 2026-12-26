package PizzaPazza.PizzaPazzaSecurity.security;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;


@Configuration
public class WebSecurityConfig {

    @Autowired
    CustomDetailsService customDetailsService;

    @Autowired
    JwtAuthorizationFilter filtroAutorizzazione;

    @Autowired
    CustomCorsConfigurationSource corsConfigurationSource;

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    //TUTTI I FILTRI DEI PERCORSI E DEGLI ACCESSI A CHI LOGGATO E A CHI NO


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource.corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Pubblici: login, registrazione, lettura menù/stato, prenotazione ospite
                        .requestMatchers("/utente/insert", "/utente/login", "/error", "/images/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/pizzas", "/api/panuozzi", "/api/fritti", "/api/drinks", "/api/stato-locale").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/prenotazioni", "/api/contatti/**").permitAll()
                        // Notifiche Muse: accesso con chiave segreta nell'header, verificata nel controller
                        .requestMatchers(HttpMethod.GET, "/api/prenotazioni/da-notificare", "/api/prenotazioni/gestione/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/prenotazioni/gestione/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/prenotazioni/gestione/**").permitAll()
                        // Solo proprietario: gestione menù, prenotazioni, chiusura locale
                        .requestMatchers("/api/pizzas/**", "/api/panuozzi/**", "/api/fritti/**", "/api/drinks/**",
                                "/api/prenotazioni", "/api/prenotazioni/**", "/api/stato-locale")
                                .hasAuthority("PROPRIETARIO")
                        .requestMatchers("/utente/auth/**").hasAuthority("USER")
                        .requestMatchers("/utente/admin/**").hasAuthority("ADMIN")
                        .requestMatchers("/utente/propietario/**").hasAuthority("PROPRIETARIO")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(filtroAutorizzazione, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.userDetailsService(customDetailsService).passwordEncoder(passwordEncoder());
        return authenticationManagerBuilder.build();
    }

    }