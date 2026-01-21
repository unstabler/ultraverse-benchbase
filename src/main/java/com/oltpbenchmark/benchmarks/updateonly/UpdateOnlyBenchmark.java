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

import com.oltpbenchmark.WorkloadConfiguration;
import com.oltpbenchmark.api.BenchmarkModule;
import com.oltpbenchmark.api.Loader;
import com.oltpbenchmark.api.Worker;
import com.oltpbenchmark.benchmarks.updateonly.procedures.UpdateRow;
import org.apache.commons.configuration2.XMLConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class UpdateOnlyBenchmark extends BenchmarkModule {
    private static final Logger LOG = LoggerFactory.getLogger(UpdateOnlyBenchmark.class);

    private final int rowCount;
    private final int updatesPerTxn;
    private final int hotspotPercent;
    private final int hotspotRows;

    public UpdateOnlyBenchmark(WorkloadConfiguration workConf) {
        super(workConf);

        int computedRows = (int) Math.round(UpdateOnlyConstants.BASE_RECORD_COUNT * workConf.getScaleFactor());
        if (workConf.dbrows > 0) {
            computedRows = (int) workConf.dbrows;
        }
        if (computedRows < 1) {
            computedRows = 1;
        }

        XMLConfiguration xml = workConf.getXmlConfig();
        int configuredUpdatesPerTxn = UpdateOnlyConstants.DEFAULT_UPDATES_PER_TXN;
        int configuredHotspotPercent = UpdateOnlyConstants.DEFAULT_HOTSPOT_PERCENT;
        int configuredHotspotRows = Math.max(1, computedRows / 100);

        if (xml != null) {
            configuredUpdatesPerTxn = xml.getInt("updatesPerTxn", configuredUpdatesPerTxn);
            configuredHotspotPercent = xml.getInt("hotspotPercent", configuredHotspotPercent);
            configuredHotspotRows = xml.getInt("hotspotRows", configuredHotspotRows);
        }

        if (configuredUpdatesPerTxn < 1) {
            configuredUpdatesPerTxn = 1;
        }
        if (configuredHotspotPercent < 0) {
            configuredHotspotPercent = 0;
        }
        if (configuredHotspotPercent > 100) {
            configuredHotspotPercent = 100;
        }
        if (configuredHotspotRows < 1) {
            configuredHotspotRows = 1;
        }
        if (configuredHotspotRows > computedRows) {
            configuredHotspotRows = computedRows;
        }

        this.rowCount = computedRows;
        this.updatesPerTxn = configuredUpdatesPerTxn;
        this.hotspotPercent = configuredHotspotPercent;
        this.hotspotRows = configuredHotspotRows;

        LOG.info("updateonly config: rows={}, updatesPerTxn={}, hotspotPercent={}, hotspotRows={}",
                this.rowCount, this.updatesPerTxn, this.hotspotPercent, this.hotspotRows);
    }

    public int getRowCount() {
        return rowCount;
    }

    public int getUpdatesPerTxn() {
        return updatesPerTxn;
    }

    public int getHotspotPercent() {
        return hotspotPercent;
    }

    public int getHotspotRows() {
        return hotspotRows;
    }

    @Override
    protected List<Worker<? extends BenchmarkModule>> makeWorkersImpl() {
        List<Worker<? extends BenchmarkModule>> workers = new ArrayList<>();
        for (int i = 0; i < workConf.getTerminals(); ++i) {
            workers.add(new UpdateOnlyWorker(this, i));
        }
        return workers;
    }

    @Override
    protected Loader<UpdateOnlyBenchmark> makeLoaderImpl() {
        return new UpdateOnlyLoader(this);
    }

    @Override
    protected Package getProcedurePackageImpl() {
        return UpdateRow.class.getPackage();
    }
}
