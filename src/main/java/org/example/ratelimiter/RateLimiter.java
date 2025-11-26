package org.example.ratelimiter;

/**
 * Generické rozhraní pro algoritmy omezující rychlost.
 * <p>
 * Implementace tohoto rozhraní vynucují limity požadavků pro jednotlivé klienty
 * (identifikované jejich jedinečným {@code clientId}) pomocí strategie Token Bucket * </p>
 *
 * <p>
 * Hlavní odpovědností {@code RateLimiter} je určit, zda by měl být příchozí * požadavek povolen na základě aktuálního využití klientem a nakonfigurovaných limitů.
 * Vyhodnocení se provádí pro každý požadavek a mělo by být navrženo tak, aby fungovalo efektivně * za podmínek vysoké souběžnosti.
 * </p>
 *
 * <h2>Typické použití</h2>
 * <pre>{@code
 * RateLimiter limiter = new TokenBucketRateLimiter(configService);
 * RateLimitResult result = limiter.allowRequest("clientA");
 *
 * if (result.isAllowed()) {
 * // Pokračovat v požadavku
 * } else {
 * // Vrátit nastavení hlavičky HTTP 429 Příliš mnoho požadavků
 * }
 * </pre>
 * <h2>Bezpečnost vlákna</h2>
 * Implementace by měly být bezpečné pro vlákna, protože mohou být vyvolány současně z * více vláken pro zpracování požadavků.
 * <h2>Distribuovaná prostředí</h2>
 * Pro nasazení s více uzly (např. za vyrovnávačem zátěže) by implementace měly * zvážit použití sdíleného externího úložiště (Redis, Hazelcast atd.) pro udržení * konzistentního stavu napříč instancemi.
 */

public interface RateLimiter {

    /**
     * @param clientId unikátní identifikátor klienta (API key, IP, atd.)
     * @return {@link RateLimitResult} popisující, zda je požadavek povolen, a poskytující
     * další metadata, jako jsou zbývající tokeny a čas opakování po
     */
    RateLimitResult allowRequest(String clientId);
}
