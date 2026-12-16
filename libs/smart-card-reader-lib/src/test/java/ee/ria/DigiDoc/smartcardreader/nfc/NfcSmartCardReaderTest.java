// SPDX-FileCopyrightText: Estonian Information System Authority
// SPDX-License-Identifier: LGPL-2.1-or-later

package ee.ria.DigiDoc.smartcardreader.nfc;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.content.Context;
import android.nfc.tech.IsoDep;

import org.bouncycastle.util.encoders.Hex;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import ee.ria.DigiDoc.utilsLib.logging.LoggingUtil;

public final class NfcSmartCardReaderTest {

    private final List<String> logged = new ArrayList<>();
    private final Context context = mock(Context.class);
    private Logger logger;

    @BeforeEach
    public void setUp() {
        logger = Logger.getLogger(NfcSmartCardReaderTest.class.getName());
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                logged.add(logRecord.getMessage());
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        LoggingUtil.Companion.initialize(context, logger, true);
    }

    @AfterEach
    public void tearDown() {
        LoggingUtil.Companion.initialize(context, logger, false);
        for (Handler handler : logger.getHandlers()) {
            logger.removeHandler(handler);
        }
    }

    @Test
    public void transmit_logsApduHeaderAndLengthButNotData() throws Exception {
        String data = "313233340000ffffffffffff";
        IsoDep isoDep = mock(IsoDep.class);
        when(isoDep.transceive(any(byte[].class))).thenReturn(Hex.decode("9000"));
        NfcSmartCardReader reader = readerOver(isoDep);

        reader.transmit(Hex.decode("002000010c" + data));

        assertThat(logged).contains(
                "ee.ria.DigiDoc.smartcardreader.nfc.NfcSmartCardReader: C-APDU: 0x00 0x20 0x00 0x01, 17 bytes");
        for (String message : logged) {
            assertThat(message.toLowerCase()).doesNotContain(data);
            assertThat(message.toLowerCase()).doesNotContain("31323334");
        }
    }

    private static NfcSmartCardReader readerOver(IsoDep isoDep) throws ReflectiveOperationException {
        NfcSmartCardReader reader = mock(NfcSmartCardReader.class,
                withSettings().mockMaker(MockMakers.SUBCLASS).defaultAnswer(CALLS_REAL_METHODS));
        Field card = NfcSmartCardReader.class.getDeclaredField("card");
        card.setAccessible(true);
        card.set(reader, isoDep);
        return reader;
    }
}
