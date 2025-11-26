package org.example.ratelimiter;

import java.time.Duration;

/**
 * Představuje výsledek rozhodnutí o omezení rychlosti.
 * <p>
 * Tento objekt je vrácen objektem {@link RateLimiter} a poskytuje jak rozhodnutí,
 * zda je požadavek povolen, tak kontextové informace užitečné pro klienty API
 * a monitorovací systémy.
 * </p>
 *
 * <h2>Pole</h2>
 * <ul>
 * <li>{@code allowed} – zda může požadavek pokračovat</li>
 * <li>{@code remainingTokens} – počet dostupných tokenů po tomto vyhodnocení</li>
 * <li>{@code retryAfter} – jak dlouho musí klient čekat, než provede další požadavek</li>
 * <li>{@code limit} – maximální počet tokenů dostupných v nakonfigurovaném intervalu</li>
 * <li>{@code window} – logické časové okno pro limit rychlosti, používané pro dokumentaci a monitorování</li>
 * </ul>
 *
 * <h2>Integrace REST API</h2>
 * <p>
 * Tyto hodnoty lze přímo namapovat na záhlaví odpovědi HTTP, například:
 * </p>
 *
 * <pre>
 * X-RateLimit-Limit: limit
 * X-RateLimit-Remaining: remainingTokens
 * Retry-After: retryAfter.getSeconds()
 * </pre>
 *
 * <p>
 * Díky tomu je {@code RateLimitResult} vhodný pro integraci do HTTP filtrů,
 * interceptorů nebo API bran.
 * </p>
 */
public class RateLimitResult {

    private final boolean allowed;
    private final int remainingTokens;
    private final Duration retryAfter;
    private final int limit;
    private final Duration window;

    /**
     * Vytvoří nový neměnný výsledek vyhodnocení omezení rychlosti.
     *
     * @param allowed určuje, zda je povoleno pokračovat v požadavku.
     * @param remainingTokens počet tokenů zbývajících po tomto vyhodnocení.
     * @param retryAfter doba čekání před přijetím dalšího požadavku.
     * @param limit maximální počet povolených požadavků v rámci nakonfigurovaného okna.
     * @param window doba trvání představující nakonfigurované limitní okno (např. 1 sekunda, 1 minuta).
     */
    public RateLimitResult(boolean allowed,
                           int remainingTokens,
                           Duration retryAfter,
                           int limit,
                           Duration window) {

        this.allowed = allowed;
        this.remainingTokens = remainingTokens;
        this.retryAfter = retryAfter;
        this.limit = limit;
        this.window = window;
    }

    /** @return {@code true} pokud je požadavek povolen, jinak {@code false} */
    public boolean isAllowed() {
        return allowed;
    }

    /** @return zbývající tokeny po vyhodnocení tohoto požadavku */
    public int getRemainingTokens() {
        return remainingTokens;
    }

    /**
     * Vrátí časový interval, po kterém může klient zopakovat požadavek.
     * <p>
     * Pokud byl požadavek povolen, tato hodnota může být {@code Duration.ZERO}.
     *
     * @return retry-after duration
     */
    public Duration getRetryAfter() {
        return retryAfter;
    }

    /** @return maximální povolený počet požadavků v nakonfigurovaném okně */
    public int getLimit() {
        return limit;
    }

    /** @return logické časové okno spojené s tímto limitem rychlosti */
    public Duration getWindow() {
        return window;
    }

    public static RateLimitResult allowed(long remainingTokens,
                                          long capacity
                                          ) {
        return new RateLimitResult(
                true,
                (int) remainingTokens,
                Duration.ZERO,
                (int) capacity,
                Duration.ZERO
        );
    }

    public static RateLimitResult rejected(Duration retryAfter,
                                           long remainingTokens,
                                           long capacity
                                         ) {
        return new RateLimitResult(
                false,
                0,
                retryAfter,
                (int) capacity,
                retryAfter
        );
    }
    /** Vyžadováno testem: limiter.allowRequest().allowed() */
    public boolean allowed() {
        return allowed;
    }
    public int remainingTokens() {
        return remainingTokens;
    }

    public Duration retryAfter() {
        return retryAfter;
    }

    public int limit() {
        return limit;
    }

    public Duration window() {
        return window;
    }

}

