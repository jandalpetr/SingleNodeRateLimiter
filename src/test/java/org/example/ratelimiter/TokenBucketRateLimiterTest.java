package org.example.ratelimiter;

import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TokenBucketRateLimiterTest {
    TokenBucketRateLimiterTest() {
    }
    /**
     * Ověřuje základní chování algoritmu Token Bucket. *
     * - Kapacita bucketu = 3 tokeny
     * - Doplňování = 1 token/sekundu (ale během tohoto rychlého testu by k žádnému doplňování nemělo dojít)
     *
     * Očekávané chování:
     * 1) První 3 požadavky jsou povoleny (kapacita je spotřebována)
     * 2) Všechny následující požadavky jsou odmítnuty, protože bucket je prázdný
     */
    @Test
    void shouldAllowUpToCapacityImmediately() {
        RateLimiter limiter = new TokenBucketRateLimiter(3L, 1L);
        Assertions.assertTrue(limiter.allowRequest("clientA").allowed());
        Assertions.assertTrue(limiter.allowRequest("clientA").allowed());
        Assertions.assertTrue(limiter.allowRequest("clientA").allowed());
        Assertions.assertFalse(limiter.allowRequest("clientA").allowed());
        Assertions.assertFalse(limiter.allowRequest("clientA").allowed());
    }
    /**
     * Ověřuje, zda TokenBucketRateLimiter správně hlásí počet
     * zbývajících tokenů po každém požadavku.
     *
     * Testovací scénář:
     * - Počáteční kapacita koše je 3 tokeny.
     * - Během tohoto testu by nemělo dojít k žádnému doplnění (rychlost doplňování = 1 token/s, test běží rychleji).
     *
     * Očekávané chování:
     * 1) První požadavek spotřebuje token → zbývá = 2
     * 2) Druhý požadavek spotřebuje token → zbývá = 1
     * 3) Třetí požadavek spotřebuje token → zbývá = 0
     * 4) Čtvrtý požadavek je odmítnut (košík prázdný), ale remainingTokens() by měl stále hlásit 0
     *
     * Tento test zajišťuje, že omezovač rychlosti přesně sleduje vyčerpání tokenů
     * a že remainingTokens() vždy odráží správný stav.
     */
    @Test
    void shouldExposeRemainingTokensCorrectly() {
        RateLimiter limiter = new TokenBucketRateLimiter(3L, 1L);
        RateLimitResult r1 = limiter.allowRequest("clientA");
        Assertions.assertEquals(2, r1.remainingTokens());
        RateLimitResult r2 = limiter.allowRequest("clientA");
        Assertions.assertEquals(1, r2.remainingTokens());
        RateLimitResult r3 = limiter.allowRequest("clientA");
        Assertions.assertEquals(0, r3.remainingTokens());
        RateLimitResult r4 = limiter.allowRequest("clientA");
        Assertions.assertEquals(0, r4.remainingTokens());
    }
    /**
     * <p>
     * Ověřuje, zda metoda getter <code>remainingTokens()</code> v * {@link RateLimitResult} správně vrací počet zbývajících tokenů,
     * který byl zadán během konstrukce objektu.
     * </p>
     *
     * <h3>Testovací scénář</h3>
     * <ul>
     * <li>Instance {@link RateLimitResult} je vytvořena s
     * <code>remainingTokens = 5</code>.</li>
     * <li>Není provedena žádná logika omezující rychlost; Toto je čistý test POJO getteru.</li>
     * </ul>
     *
     * <h3>Očekávané chování</h3>
     * <ul>
     * <li>Metoda <code>remainingTokens()</code> musí vrátit přesně stejnou * celočíselnou hodnotu (5), která byla předána konstruktoru.</li>
     * <li>Nemělo by dojít k žádné modifikaci ani interní transformaci hodnoty.</li>
     * </ul>
     *
     * <p>
     * Tento test zajišťuje, že {@link RateLimitResult} spolehlivě zpřístupňuje svůj interní * stav, což je nezbytné pro klienty a monitorovací nástroje, které se spoléhají na * počet zbývajících tokenů pro ladění nebo introspekci limitu rychlosti.
     * </p>
     */
    @Test
    void remainingTokensGetterShouldReturnValue() {
        RateLimitResult result = new RateLimitResult(true, 5, Duration.ZERO, 10, Duration.ZERO);
        Assertions.assertEquals(5, result.remainingTokens());
    }
    /**
     * Ověřuje, zda omezovač rychlosti správně vypočítá a zpřístupní dobu trvání opakování po
     * když je zásobník tokenů prázdný.
     *
     * Testovací scénář:
     * - Kapacita zásobníku je 1 token.
     * - Rychlost doplňování je 1 token za sekundu.
     * - První požadavek spotřebuje jediný dostupný token (zbývá → 0).
     * - Druhý požadavek proběhne bezprostředně poté, než může dojít k jakémukoli doplnění.
     *
     * Očekávané chování:
     * - Druhý požadavek musí být odmítnut.
     * - retryAfter() by měl být > 0 milisekund, dokud nebude k dispozici další token.
     */
    @Test
    void shouldExposeRetryAfterWhenBucketIsEmpty() throws InterruptedException {
        RateLimiter limiter = new TokenBucketRateLimiter(1L, 1L);
        Assertions.assertTrue(limiter.allowRequest("clientA").allowed());
        RateLimitResult r = limiter.allowRequest("clientA");
        Assertions.assertFalse(r.allowed());
        Assertions.assertTrue(r.retryAfter().toMillis() > 0L);
    }
    /**
     * <p>
     * Ověřuje, zda metoda getter <code>retryAfter()</code> v {@link RateLimitResult}
     * vrací přesnou instanci {@link Duration}, která byla poskytnuta během konstrukce.
     * </p>
     *
     * <h3>Testovací scénář</h3>
     * <ul>
     * <li>Vytvořte Duration o délce 500 ms.</li>
     * <li>Vytvořte RateLimitResult obsahující tuto Duration.</li>
     * </ul>
     *
     * <h3>Očekávané chování</h3>
     * <ul>
     * <li>Měření getteru musí vracet stejnou hodnotu Duration.</li>
     * </ul>
     */
    @Test
    void retryAfterGetterShouldReturnValue() {
        Duration d = Duration.ofMillis(500L);
        RateLimitResult result = new RateLimitResult(false, 0, d, 3, Duration.ofSeconds(1L));
        Assertions.assertEquals(d, result.retryAfter());
    }

    /**
     * <p>
     * Ověřuje, zda metoda <code>limit()</code> v {@link RateLimitResult}
     * správně vrací limitní hodnotu, která byla přiřazena během konstrukce objektu.
     * </p>
     *
     * <h3>Testovací scénář</h3>
     * <ul>
     * <li>Instance {@link RateLimitResult} je vytvořena s definovanou limitní hodnotou (např. 3).</li>
     * <li>Není zapojeno žádné chování omezující rychlost; Toto je čistě POJO getter test.</li>
     * </ul>
     *
     * <h3>Očekávané chování</h3>
     * <ul>
     * <li>Metoda <code>limit()</code> musí během konstrukce vracet přesnou celočíselnou hodnotu.</li>
     * <li>Nesmí docházet k žádné transformaci, nastavení výchozího nastavení ani interní modifikaci —
     * vrácená hodnota se musí <em>přesně</em> shodovat s argumentem konstruktoru.</li>
     * </ul>
     *
     * <p>
     * Tento test zajišťuje, že {@link RateLimitResult} spolehlivě zpřístupňuje své interní
     * pole <code>limit</code>, které je nezbytné pro ladění a pro generování
     * hlaviček odpovědi HTTP souvisejících s limitem rychlosti, jako je <code>X-RateLimit-Limit</code>.
     * </p>
     */
    @Test
    void limitGetterShouldReturnValue() {
        RateLimitResult result = new RateLimitResult(true, 5, Duration.ZERO, 3, Duration.ofSeconds(1L));
        Assertions.assertEquals(3, result.limit());
    }
    /**
     * <p>
     * Ověřuje, zda metoda <code>window()</code> v {@link RateLimitResult}
     * správně vrací logické časové okno spojené s politikou limitu rychlosti.
     * </p>
     *
     * <h3>Testovací scénář</h3>
     * <ul>
     * <li>Vytvořte instanci {@link Duration} reprezentující okno limitu rychlosti
     * (např. 1 sekunda).</li>
     * <li>Vytvořte objekt {@link RateLimitResult} s použitím této doby trvání okna.</li>
     * <li>Zavolejte getter <code>window()</code>.</li>
     * </ul>
     *
     * <h3>Očekávané chování</h3>
     * <ul>
     * <li>Getter musí vrátit přesně stejnou instanci {@code Duration}, která byla * poskytnuta během konstrukce.</li>
     * <li>Nemělo by docházet k žádnému přepočítání, normalizaci ani transformaci.</li>
     * </ul>
     *
     * <p>
     * Tento test zajišťuje, že {@link RateLimitResult} spolehlivě zpřístupňuje nakonfigurované
     * okno limitu rychlosti, což je důležité pro diagnostiku, monitorování a generování
     * HTTP hlaviček, jako například <code>Okno limitu X-Rate</code>.
     * </p>
     */
    @Test
    void windowGetterShouldReturnValue() {
        RateLimitResult result = new RateLimitResult(true, 5, Duration.ZERO, 3, Duration.ofSeconds(1L));
        Assertions.assertEquals(Duration.ofSeconds(1L), result.window());
    }

    /**
     * <p>
     * Ověřuje, zda je úložiště tokenů v průběhu času doplňováno podle nakonfigurované
     * rychlosti doplňování a zda jsou po doplnění povoleny nové požadavky.
     * </p>
     *
     * <h3>Testovací scénář</h3>
     * <ul>
     * <li>Kapacita kontejneru je <b>1 token</b>.</li>
     * <li>Rychlost doplňování je <b>1 token za sekundu</b>.</li>
     * <li>První požadavek spotřebuje jediný dostupný token (zbývá → 0).</li>
     * <li>Okamžitý druhý požadavek je odmítnut, protože kontejner je prázdný.</li>
     * <li>Test poté čeká o něco déle než jeden interval doplňování (např. 1,1 sekundy).</li>
     * <li>Po čekání by měl být nový požadavek znovu povolen, protože token * byl doplněn.</li>
     * </ul>
     *
     * <h3>Očekávané chování</h3>
     * <ul>
     * <li>Druhý požadavek (před doplněním) musí být <b>odmítnut</b>.</li>
     * <li>Po čekání alespoň na jeden interval doplňování musí být odeslán další požadavek být
     * <b>povoleno</b>.</li>
     * </ul>
     *
     * <p>
     * Tento test ověřuje základní chování algoritmu Token Bucket založené na čase:
     * tokeny jsou vyčerpávány požadavky a v průběhu času doplňovány, což umožňuje nové požadavky
     * po uplynutí nakonfigurovaného intervalu doplňování.
     * </p>
     */
    @Test
    void shouldRefillTokensOverTime() throws InterruptedException {
        RateLimiter limiter = new TokenBucketRateLimiter(1L, 1L);
        RateLimitResult first = limiter.allowRequest("clientA");
        Assertions.assertTrue(first.allowed(), "První požadavek by měl být povolen s počátečním tokenem");
        RateLimitResult second = limiter.allowRequest("clientA");
        Assertions.assertFalse(second.allowed(), "Druhý okamžitý požadavek by měl být odmítnut, když je kontejner prázdný");
        Thread.sleep(1100L);
        RateLimitResult afterRefill = limiter.allowRequest("clientA");
        Assertions.assertTrue(afterRefill.allowed(), "Požadavek po intervalu doplňování by měl být znovu povolen");
    }


    /**
     * <p>
     * Ověřuje, zda je omezení rychlosti aplikováno nezávisle na identifikátor klienta
     * a zda každý klient má svůj vlastní logický token bucket.
     * </p>
     *
     * <h3>Testovací scénář</h3>
     * <ul>
     * <li>Omezovač je nakonfigurován s kapacitou <b>2 tokeny</b> a rychlostí doplňování * <b>1 token za sekundu</b>.</li>
     * <li><code>clientA</code> odešle dva požadavky, oba by měly být povoleny (kapacita spotřebována).</li>
     * <li>Třetí požadavek od <code>clientA</code> je odmítnut, protože jeho kontejner je prázdný.</li>
     * <li><code>clientB</code> začíná s novým kontejnerem a měl by mít stále povoleno
     * odeslat dva požadavky nezávisle na <code>clientA</code>.</li>
     * </ul>
     *
     * <h3>Očekávané chování</h3>
     * <ul>
     * <li>Požadavky od <code>clientA</code> jsou omezeny podle stavu jeho vlastního kontejneru.</li>
     * <li>Požadavky od <code>clientB</code> jsou nejsou ovlivněny používáním <code>clientA</code>
     * a mají samostatnou kapacitu.</li>
     * </ul>
     *
     * <p>
     * Tento test zajišťuje, že implementace udržuje samostatné tokenové buckety pro každé ID klienta,
     * což je základní požadavek pro správné omezení rychlosti na klienta.
     * </p>
     */
    @Test
    void shouldApplyLimitsIndependentlyPerClient() {
        RateLimiter limiter = new TokenBucketRateLimiter(2L, 1L);
        RateLimitResult a1 = limiter.allowRequest("clientA");
        RateLimitResult a2 = limiter.allowRequest("clientA");
        RateLimitResult a3 = limiter.allowRequest("clientA");
        Assertions.assertTrue(a1.allowed(), "První požadavek od klientaA by měl být povolen");
        Assertions.assertTrue(a2.allowed(), "Druhy požadavek od klientaA by měl být povolen");
        Assertions.assertFalse(a3.allowed(), "Treti požadavek od klientaA by měl být odmitnut (bucket prazdny)");
        RateLimitResult b1 = limiter.allowRequest("clientB");
        RateLimitResult b2 = limiter.allowRequest("clientB");
        RateLimitResult b3 = limiter.allowRequest("clientB");
        Assertions.assertTrue(b1.allowed(), "První požadavek od klientaB by měl být povolen");
        Assertions.assertTrue(b2.allowed(), "Druhy požadavek od klientaB by měl být povolen");
        Assertions.assertFalse(b3.allowed(), "Treti požadavek od klientaB by měl být odmitnut (bucket prazdny)");
    }
}

