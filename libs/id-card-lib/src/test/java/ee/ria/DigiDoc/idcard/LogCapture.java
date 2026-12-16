// SPDX-FileCopyrightText: Estonian Information System Authority
// SPDX-License-Identifier: LGPL-2.1-or-later

package ee.ria.DigiDoc.idcard;

import static org.mockito.Mockito.mock;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import ee.ria.DigiDoc.utilsLib.logging.LoggingUtil;

final class LogCapture implements AutoCloseable {

    private final List<String> messages = new ArrayList<>();
    private final Context context = mock(Context.class);
    private final Logger logger;
    private final Handler handler = new Handler() {
        @Override
        public void publish(LogRecord logRecord) {
            messages.add(logRecord.getMessage());
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    };

    LogCapture(String name) {
        logger = Logger.getLogger(name);
        logger.setUseParentHandlers(false);
        logger.addHandler(handler);
        LoggingUtil.Companion.initialize(context, logger, true);
    }

    List<String> messages() {
        return messages;
    }

    @Override
    public void close() {
        LoggingUtil.Companion.initialize(context, logger, false);
        for (Handler attached : logger.getHandlers()) {
            logger.removeHandler(attached);
        }
    }
}
