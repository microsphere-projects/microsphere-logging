/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.microsphere.logging.log4j2.constants;


import org.junit.jupiter.api.Test;

import static io.microsphere.logging.constants.PropertyConstants.MICROSPHERE_LOGGING_PROPERTY_NAME_PREFIX;
import static io.microsphere.logging.log4j2.constants.PropertyConstants.MICROSPHERE_LOG4J2_APPENDER_PROPERTY_NAME_PREFIX;
import static io.microsphere.logging.log4j2.constants.PropertyConstants.MICROSPHERE_LOG4J2_PROPERTY_NAME_PREFIX;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link PropertyConstants} Test
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see PropertyConstants
 * @since 1.0.0
 */
class PropertyConstantsTest {

    @Test
    void testConstants() {
        assertEquals("microsphere.logging.log4j2.", MICROSPHERE_LOG4J2_PROPERTY_NAME_PREFIX);
        assertEquals("microsphere.logging.log4j2.appender.", MICROSPHERE_LOG4J2_APPENDER_PROPERTY_NAME_PREFIX);
    }
}
