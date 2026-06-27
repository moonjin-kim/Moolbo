package com.study.opsagent.application.schema;

import com.study.opsagent.domain.schema.SchemaSnapshot;

public interface SchemaSnapshotReader {

    SchemaSnapshot read();
}
