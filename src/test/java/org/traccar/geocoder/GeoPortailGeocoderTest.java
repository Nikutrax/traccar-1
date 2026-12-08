package org.traccar.geocoder;

import org.junit.jupiter.api.Test;

import jakarta.json.Json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class GeoPortailGeocoderTest {

    @Test
    public void testDocumentedResponse() {
        var geocoder = new GeoPortailGeocoder(null, null, 0, new AddressFormat());
        var json = Json.createObjectBuilder()
                .add("count", 1)
                .add("results", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("street", "Avenue Gaston Diderich")
                                .add("number", "54")
                                .add("locality", "Luxembourg")
                                .add("postal_code", "1420")
                                .add("country_code", "lu")))
                .build();

        var address = geocoder.parseAddress(json);
        assertEquals("54", address.getHouse());
        assertEquals("Avenue Gaston Diderich", address.getStreet());
        assertEquals("Luxembourg", address.getSettlement());
        assertEquals("1420", address.getPostcode());
        assertEquals("LU", address.getCountry());
        assertEquals("54 Avenue Gaston Diderich, 1420 Luxembourg, LU", address.getFormattedAddress());
    }

    @Test
    public void testAlternateFields() {
        var geocoder = new GeoPortailGeocoder(null, null, 0, new AddressFormat());
        var json = Json.createObjectBuilder()
                .add("results", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("street", "Example Street")
                                .add("postnumber", "12")
                                .add("zip", "1234")
                                .add("Locality", "Luxembourg")
                                .add("address", "12 Example Street")))
                .build();

        var address = geocoder.parseAddress(json);
        assertEquals("12", address.getHouse());
        assertEquals("1234", address.getPostcode());
        assertEquals("Luxembourg", address.getSettlement());
        assertEquals("12 Example Street", address.getFormattedAddress());
    }

    @Test
    public void testEmptyResponse() {
        var geocoder = new GeoPortailGeocoder(null, null, 0, new AddressFormat());
        assertNull(geocoder.parseAddress(Json.createObjectBuilder().build()));
        assertNull(geocoder.parseAddress(Json.createObjectBuilder()
                .add("results", Json.createArrayBuilder()).build()));
        assertNull(geocoder.parseAddress(Json.createObjectBuilder()
                .add("results", Json.createArrayBuilder().add(Json.createObjectBuilder())).build()));
    }

}
