/*
 * Copyright 2020 by OLTPBenchmark Project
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

package com.oltpbenchmark.benchmarks.updateonly;

import com.oltpbenchmark.api.Loader;
import com.oltpbenchmark.api.LoaderThread;
import com.oltpbenchmark.catalog.Table;
import com.oltpbenchmark.util.SQLUtil;
import com.oltpbenchmark.util.TextGenerator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class UpdateOnlyLoader extends Loader<UpdateOnlyBenchmark> {
    private static final int PAD_LENGTH = 64;

    private final int rowCount;

    public UpdateOnlyLoader(UpdateOnlyBenchmark benchmark) {
        super(benchmark);
        this.rowCount = benchmark.getRowCount();
    }

    @Override
    public List<LoaderThread> createLoaderThreads() {
        List<LoaderThread> threads = new ArrayList<>();
        int numLoaders = this.benchmark.getWorkloadConfiguration().getLoaderThreads();
        int itemsPerThread = Math.max(this.rowCount / numLoaders, 1);
        int numRecordThreads = (int) Math.ceil((double) this.rowCount / itemsPerThread);

        for (int i = 0; i < numRecordThreads; i++) {
            final int lo = i * itemsPerThread + 1;
            final int hi = Math.min(this.rowCount, (i + 1) * itemsPerThread);
            threads.add(new LoaderThread(this.benchmark) {
                @Override
                public void load(Connection conn) throws SQLException {
                    loadTable(conn, lo, hi);
                }
            });
        }
        return threads;
    }

    private void loadTable(Connection conn, int lo, int hi) throws SQLException {
        Random rand = this.benchmark.rng();
        Table catalogTbl = this.benchmark.getCatalog().getTable(UpdateOnlyConstants.TABLE_NAME);
        String sql = SQLUtil.getInsertSQL(catalogTbl, this.getDatabaseType());
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            int batch = 0;
            for (int i = lo; i <= hi; i++) {
                stmt.setInt(1, i);
                stmt.setInt(2, rand.nextInt(Integer.MAX_VALUE));
                stmt.setString(3, TextGenerator.randomStr(rand, PAD_LENGTH));
                stmt.addBatch();

                if (++batch >= workConf.getBatchSize()) {
                    stmt.executeBatch();
                    batch = 0;
                }
            }
            if (batch > 0) {
                stmt.executeBatch();
            }
        }
    }
}
