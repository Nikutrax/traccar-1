/*
 * Copyright 2026 NikuTRAX GmbH
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.traccar.geocoder;

import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Client;
import java.util.Locale;

public class GeoPortailGeocoder extends JsonGeocoder {

    public GeoPortailGeocoder(Client client, String url, int cacheSize, AddressFormat addressFormat) {
        super(client, (url != null ? url : "https://apiv4.geoportail.lu/geocode/reverse")
                + "?lat=%f&lon=%f", cacheSize, addressFormat);
    }

    private String readAlternative(JsonObject result, String key, String alternative) {
        String value = readValue(result, key);
        return value != null ? value : readValue(result, alternative);
    }

    @Override
    public Address parseAddress(JsonObject json) {
        var results = readArray(json, "results");
        if (results == null || results.isEmpty() || !(results.get(0) instanceof JsonObject result)) {
            return null;
        }

        Address address = new Address();
        address.setStreet(readValue(result, "street"));
        address.setHouse(readAlternative(result, "number", "postnumber"));
        address.setPostcode(readAlternative(result, "postal_code", "zip"));
        address.setSettlement(readAlternative(result, "locality", "Locality"));
        String country = readValue(result, "country_code");
        address.setCountry(country != null ? country.toUpperCase(Locale.ROOT) : "LU");
        String formatted = readAlternative(result, "address", "name");
        if (formatted == null && address.getStreet() == null && address.getSettlement() == null) {
            return null;
        }
        address.setFormattedAddress(formatted != null ? formatted
                : new AddressFormat("%h %r, %p %t, %c").format(address));
        return address;
    }

}
