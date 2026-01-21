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

package com.oltpbenchmark.benchmarks.updateonly.procedures;

import com.oltpbenchmark.api.Procedure;
import com.oltpbenchmark.api.SQLStmt;
import com.oltpbenchmark.benchmarks.updateonly.UpdateOnlyConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpdateRow extends Procedure {
    public final SQLStmt updateStmt = new SQLStmt(
            "UPDATE " + UpdateOnlyConstants.TABLE_NAME + " SET value = value + 1 WHERE id = ?"
    );

    public void run(Connection conn, int id) throws SQLException {
        try (PreparedStatement stmt = this.getPreparedStatement(conn, updateStmt)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
