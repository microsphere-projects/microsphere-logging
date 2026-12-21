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

package io.microsphere.logging.test.junit4;

import io.microsphere.logging.Logging;
import org.junit.runner.Description;
import org.junit.runners.model.Statement;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static io.microsphere.logging.LoggingUtils.loadAll;
import static io.microsphere.util.ClassLoaderUtils.getClassLoader;

/**
 * The {@link Statement} repeats the execution with the specified logging levels.
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see Statement
 * @since 1.0.0
 */
public class LoggingLevelsStatement extends Statement {

    protected final Statement next;

    protected final Description description;

    protected final Class<?> testClass;

    /**
     * The logging levels to iterate, kept in declaration order (duplicates removed).
     */
    protected final Set<String> levels;

    /**
     * Creates a new {@link LoggingLevelsStatement} with the specified statement, description, and logging levels.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   LoggingLevelsStatement statement = new LoggingLevelsStatement(base, description, "TRACE", "DEBUG", "INFO");
     * }</pre>
     *
     * @param next        the original JUnit {@link Statement} to wrap
     * @param description the test {@link Description}
     * @param levels      the logging level names to iterate
     *
     */
    protected LoggingLevelsStatement(Statement next, Description description, String... levels) {
        this.next = next;
        this.description = description;
        this.testClass = description.getTestClass();
        // A LinkedHashSet keeps the declaration order of the levels and removes duplicates
        this.levels = new LinkedHashSet<>(Arrays.asList(levels));
    }

    /**
     * Evaluates the wrapped statement once per logging level, changing the logger level before each iteration
     * and restoring the original level afterwards.
     *
     * <h3>Example Usage</h3>
     * <pre>{@code
     *   // Used internally by LoggingLevelsRule; each test method is executed with TRACE, DEBUG and INFO level
     *   @ClassRule
     *   public static final LoggingLevelsRule rule = LoggingLevelsRule.levels("TRACE", "DEBUG", "INFO");
     * }</pre>
     */
    @Override
    public void evaluate() throws Throwable {
        Class<?> testClass = this.testClass;
        String loggerName = testClass.getPackage().getName();
        ClassLoader classLoader = getClassLoader(testClass);
        List<Logging> loggings = loadAll(classLoader);
        for (Logging logging : loggings) {
            String originalLevel = logging.getLoggerLevel(loggerName);
            try {
                for (String level : levels) {
                    logging.setLoggerLevel(loggerName, level);
                    next.evaluate();
                }
            } finally {
                // Reset original level
                logging.setLoggerLevel(loggerName, originalLevel);
            }
        }
    }
}
