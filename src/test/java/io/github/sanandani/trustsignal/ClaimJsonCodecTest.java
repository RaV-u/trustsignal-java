package io.github.sanandani.trustsignal;

import io.github.sanandani.trustsignal.codec.ClaimJsonCodec;
import io.github.sanandani.trustsignal.model.Claim;
import io.github.sanandani.trustsignal.model.SignedClaim;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClaimJsonCodecTest {
    private final Claim claim = new Claim(
            "synthetic-id", "synthetic-subject", "synthetic statement",
            Instant.parse("2026-01-01T00:00:00Z"),
            Instant.parse("2026-02-01T00:00:00Z"));

    @Test void claimRoundTripsWithCanonicalFieldOrder() {
        String encoded = ClaimJsonCodec.encode(claim);
        assertEquals("{\"version\":1,\"id\":\"synthetic-id\",\"subject\":\"synthetic-subject\","
                + "\"statement\":\"synthetic statement\",\"issuedAt\":\"2026-01-01T00:00:00Z\","
                + "\"expiresAt\":\"2026-02-01T00:00:00Z\"}", encoded);
        assertEquals(claim, ClaimJsonCodec.decodeClaim(encoded));
    }

    @Test void escapedTextRoundTrips() {
        Claim escaped = new Claim("id", "subject\\\"one", "line one\nline two",
                Instant.EPOCH, Instant.parse("2026-01-01T00:00:00Z"));
        assertEquals(escaped, ClaimJsonCodec.decodeClaim(ClaimJsonCodec.encode(escaped)));
    }

    @Test void signedClaimRoundTripsWithUnpaddedBase64Url() {
        SignedClaim signed = new SignedClaim(claim, new byte[]{(byte) 0xfb, (byte) 0xff}, "key-1");
        String encoded = ClaimJsonCodec.encode(signed);
        SignedClaim decoded = ClaimJsonCodec.decodeSignedClaim(encoded);
        assertEquals(claim, decoded.claim());
        assertEquals("key-1", decoded.keyId());
        assertArrayEquals(signed.signature(), decoded.signature());
        assertEquals(encoded, ClaimJsonCodec.encode(decoded));
    }

    @Test void rejectsMalformedUnknownDuplicateAndFutureVersionInput() {
        assertThrows(IllegalArgumentException.class, () -> ClaimJsonCodec.decodeClaim("{}"));
        assertThrows(IllegalArgumentException.class, () -> ClaimJsonCodec.decodeClaim(
                ClaimJsonCodec.encode(claim).replace("\"version\":1", "\"version\":2")));
        assertThrows(IllegalArgumentException.class, () -> ClaimJsonCodec.decodeClaim(
                ClaimJsonCodec.encode(claim).replace("\"id\":", "\"extra\":\"x\",\"id\":")));
        assertThrows(IllegalArgumentException.class, () -> ClaimJsonCodec.decodeClaim(
                ClaimJsonCodec.encode(claim).replace("\"id\":", "\"id\":\"duplicate\",\"id\":")));
        assertThrows(IllegalArgumentException.class, () -> ClaimJsonCodec.decodeSignedClaim(
                "{\"version\":1,\"claim\":{},\"signature\":\"***\",\"keyId\":\"k\"}"));
    }
}
