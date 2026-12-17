"""Execute the actual Kotlin migration SQL against exported v1 DDL on host SQLite.
This is not Android Room execution; Android MigrationTestHelper remains NOT RUN without a device.
"""
import json
import re
import sqlite3
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCHEMAS = ROOT / 'app/schemas/com.jimin.creatorflow.data.AppDatabase'
V1 = json.loads((SCHEMAS / '1.json').read_text())['database']
V2 = json.loads((SCHEMAS / '2.json').read_text())['database']
SOURCE = (ROOT / 'app/src/main/java/com/jimin/creatorflow/data/Migrations.kt').read_text()
BLOCK = SOURCE.split('val SQL_1_TO_2 = listOf(', 1)[1].split('\n    )', 1)[0]
SQL = [json.loads('"' + match + '"') for match in re.findall(r'"((?:\\.|[^"\\])*)"', BLOCK)]


def fresh(schema):
    db = sqlite3.connect(':memory:')
    db.execute('PRAGMA foreign_keys = ON')
    for table in schema['entities']:
        db.execute(table['createSql'].replace('${TABLE_NAME}', table['tableName']))
        for index in table['indices']:
            db.execute(index['createSql'].replace('${TABLE_NAME}', table['tableName']))
    return db


class MigrationContractTest(unittest.TestCase):
    def setUp(self):
        self.db = fresh(V1)
        self.db.executescript("""
INSERT INTO channels(id,name,type,colorHex) VALUES(1,'YouTube','YOUTUBE','#DC2626');
INSERT INTO contents(id,channelId,contentType,title,targetDate,createdAt,updatedAt,caption,description) VALUES(11,1,'SHORTS','synthetic','2020-01-01',1,2,'caption','description');
INSERT INTO checklists(id,contentId,taskName,sortOrder,isCompleted) VALUES(21,11,'task',0,1);
INSERT INTO content_media(id,contentId,mediaType,localPath,mimeType,fileName,fileSize,createdAt) VALUES(31,11,'PHOTO','test.jpg','image/jpeg','synthetic.jpg',12,3);
INSERT INTO content_reminders(id,contentId,offsetMinutes,scheduledAt) VALUES(41,11,60,1000);
INSERT INTO channel_metrics(id,channelId,recordedDate,metricType,metricValue,source,createdAt,updatedAt) VALUES(51,1,'2020-01-01','VIEWS',1234,'MANUAL',10,11);
INSERT INTO channel_metrics(id,channelId,recordedDate,metricType,metricValue,source,createdAt,updatedAt) VALUES(52,1,'2020-01-01','SUBSCRIBERS',50,'MANUAL',12,13);
""")
        self.old = {t['tableName']: self.db.execute('SELECT * FROM '+t['tableName']).fetchall() for t in V1['entities']}
        with self.db:
            for sql in SQL:
                self.db.execute(sql)

    def tearDown(self):
        self.db.close()

    def test_all_five_non_metric_tables_byte_equivalent_values(self):
        for table, rows in self.old.items():
            if table != 'channel_metrics':
                self.assertEqual(rows, self.db.execute('SELECT * FROM '+table).fetchall())

    def test_metric_original_columns_ids_source_timestamps_preserved(self):
        columns = ','.join(f['columnName'] for f in V1['entities'][-1]['fields'])
        self.assertEqual(self.old['channel_metrics'], self.db.execute('SELECT '+columns+' FROM channel_metrics').fetchall())

    def test_existing_metrics_get_correct_non_invented_semantics(self):
        self.assertEqual([('CUMULATIVE_SNAPSHOT', 'SNAPSHOT:2020-01-01'), ('POINT_IN_TIME', 'POINT:2020-01-01')], self.db.execute('SELECT measurementKind,measurementKey FROM channel_metrics ORDER BY id').fetchall())
        self.assertEqual([(None,None,'COUNT',0,'')]*2, self.db.execute('SELECT periodStart,periodEnd,unit,isEstimated,rawNumberText FROM channel_metrics').fetchall())

    def test_import_and_evidence_start_empty(self):
        for table in ['ocr_imports','ocr_import_metrics']:
            self.assertEqual(0,self.db.execute('SELECT COUNT(*) FROM '+table).fetchone()[0])

    def test_migrated_columns_match_exported_v2(self):
        expected = fresh(V2)
        try:
            for table in V2['entities']:
                name=table['tableName']
                self.assertEqual(expected.execute('PRAGMA table_info('+name+')').fetchall(),self.db.execute('PRAGMA table_info('+name+')').fetchall())
        finally:
            expected.close()

    def test_migrated_indexes_match_exported_v2(self):
        expected=fresh(V2)
        try:
            for entity in V2['entities']:
                name=entity['tableName']
                def indexes(db):
                    return {row[1]:(row[2],db.execute('PRAGMA index_info('+row[1]+')').fetchall()) for row in db.execute('PRAGMA index_list('+name+')')}
                self.assertEqual(indexes(expected),indexes(self.db))
        finally:
            expected.close()

    def test_foreign_keys_remain_valid(self):
        self.assertEqual([],self.db.execute('PRAGMA foreign_key_check').fetchall())
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO ocr_imports(screenshotSha256,channelId,confirmedAt,engineVersion) VALUES('x',999,0,'test')")

    def test_period_can_coexist_with_snapshot_but_not_duplicate(self):
        sql="INSERT INTO channel_metrics(channelId,recordedDate,metricType,metricValue,source,createdAt,updatedAt,measurementKind,measurementKey,periodStart,periodEnd) VALUES(1,'2020-01-01','VIEWS',100,'OCR',20,20,'PERIOD_TOTAL','PERIOD:2019-12-26:2020-01-01','2019-12-26','2020-01-01')"
        self.db.execute(sql)
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute(sql)

    def test_screenshot_digest_is_unique(self):
        sql="INSERT INTO ocr_imports(screenshotSha256,channelId,confirmedAt,engineVersion) VALUES('hash',1,0,'test')"
        self.db.execute(sql)
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute(sql)

    def test_evidence_cascades_without_deleting_import_or_other_metrics(self):
        self.db.execute("INSERT INTO ocr_imports(id,screenshotSha256,channelId,confirmedAt,engineVersion) VALUES(1,'hash',1,0,'test')")
        self.db.execute("INSERT INTO ocr_import_metrics(importId,metricId,rawLabel,rawNumberText,bounds,editedFields) VALUES(1,51,'views','1234','0,0,1,1','')")
        self.db.execute('DELETE FROM channel_metrics WHERE id=51')
        self.assertEqual(0,self.db.execute('SELECT COUNT(*) FROM ocr_import_metrics').fetchone()[0])
        self.assertEqual(1,self.db.execute('SELECT COUNT(*) FROM ocr_imports').fetchone()[0])
        self.assertEqual(1,self.db.execute('SELECT COUNT(*) FROM channel_metrics').fetchone()[0])


if __name__ == '__main__':
    print('Host SQLite',sqlite3.sqlite_version,'; actual migration SQL, exported v1/v2. Android Room NOT RUN.',flush=True)
    unittest.main(verbosity=2)
