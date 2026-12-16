// SPDX-FileCopyrightText: Estonian Information System Authority
// SPDX-License-Identifier: LGPL-2.1-or-later

package ee.ria.DigiDoc.idcard;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import android.util.SparseArray;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public final class IdemiaPersonalDataParserTest {

    private LogCapture log;

    @BeforeEach
    public void setUp() {
        log = new LogCapture(IdemiaPersonalDataParserTest.class.getName());
    }

    @AfterEach
    public void tearDown() {
        log.close();
    }

    @Test
    public void parse_unparsableDates_logsExceptionTypeButNotTheValues() {
        PersonalData data = IdemiaPersonalDataParser.parse(
                fields("31 13 1999 EST", "39912319999", "99 99 2099"));

        assertThat(data.dateOfBirth()).isNull();
        assertThat(data.expiryDate()).isNull();
        assertThat(log.messages()).isNotEmpty();
        for (String message : log.messages()) {
            assertThat(message).contains("DateTimeParseException");
            assertThat(message).doesNotContain("1999");
            assertThat(message).doesNotContain("2099");
        }
    }

    @Test
    public void parse_personalCodeWithInvalidDate_logsExceptionTypeButNotTheCode() {
        assertThrows(IllegalArgumentException.class,
                () -> IdemiaPersonalDataParser.parse(fields("", "39913329999", "01 01 2030")));

        assertThat(log.messages()).hasSize(1);
        assertThat(log.messages().get(0))
                .endsWith(": Could not parse date of birth from personal code: DateTimeException");
    }

    private static SparseArray<String> fields(String dateAndPlaceOfBirth, String personalCode, String expiry) {
        SparseArray<String> data = new SparseArray<>();
        data.put(1, "TESTSURNAME");
        data.put(2, "TESTGIVEN");
        data.put(3, "M");
        data.put(4, "EST");
        data.put(5, dateAndPlaceOfBirth);
        data.put(6, personalCode);
        data.put(7, "AB0000000");
        data.put(8, expiry);
        return data;
    }
}
