"""Execute exported Room DDL on host SQLite. This is not Android/Room runtime validation."""
from pathlib import Path
import json
import sqlite3
import unittest

SCHEMA = Path(__file__).resolve().parents[1] / 'app/schemas/com.jimin.creatorflow.data.AppDatabase/1.json'


class ExportedSchemaTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(':memory:')
        self.db.execute('PRAGMA foreign_keys=ON')
        entities = json.loads(SCHEMA.read_text())['database']['entities']
        for entity in entities:
            table = entity['tableName']
            self.db.execute(entity['createSql'].replace('${TABLE_NAME}', table))
            for index in entity['indices']:
                self.db.execute(index['createSql'].replace('${TABLE_NAME}', table))
        self.db.execute("INSERT INTO channels(name,type,colorHex) VALUES('Test','YOUTUBE','#DC2626')")
        self.db.execute("INSERT INTO contents(channelId,contentType,title,targetDate,createdAt,updatedAt) VALUES(1,'SHORTS','Synthetic test','2026-12-15',1,1)")
        self.db.commit()

    def tearDown(self):
        self.db.close()

    def rejected(self, sql, args=()):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute(sql, args)

    def test_six_real_tables(self):
        rows = self.db.execute("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'").fetchall()
        self.assertEqual(6, len(rows))

    def test_unique_channel(self):
        self.rejected("INSERT INTO channels(name,type,colorHex) VALUES('Other','YOUTUBE','#000000')")

    def test_foreign_key(self):
        self.rejected("INSERT INTO checklists(contentId,taskName) VALUES(999,'Missing parent')")

    def test_unique_checklist_order(self):
        self.db.execute("INSERT INTO checklists(contentId,taskName) VALUES(1,'One')")
        self.rejected("INSERT INTO checklists(contentId,taskName) VALUES(1,'Duplicate')")

    def media(self, path, order):
        self.db.execute("INSERT INTO content_media(contentId,mediaType,localPath,mimeType,fileName,fileSize,sortOrder,createdAt) VALUES(1,'PHOTO',?,'image/png','test.png',1,?,1)", (path, order))

    def test_unique_media_path_and_order(self):
        self.media('a.png', 0)
        with self.assertRaises(sqlite3.IntegrityError):
            self.media('a.png', 1)
        with self.assertRaises(sqlite3.IntegrityError):
            self.media('b.png', 0)

    def test_unique_reminder_offset(self):
        self.db.execute("INSERT INTO content_reminders(contentId,offsetMinutes,scheduledAt) VALUES(1,60,100)")
        self.rejected("INSERT INTO content_reminders(contentId,offsetMinutes,scheduledAt) VALUES(1,60,200)")

    def test_unique_metric(self):
        sql = "INSERT INTO channel_metrics(channelId,recordedDate,metricType,metricValue,source,createdAt,updatedAt) VALUES(1,'2026-12-15','VIEWS',?,'MANUAL',1,1)"
        self.db.execute(sql, (1,))
        self.rejected(sql, (2,))

    def test_cascade_and_channel_restrict(self):
        self.db.execute("INSERT INTO checklists(contentId,taskName) VALUES(1,'One')")
        self.media('a.png', 0)
        self.db.execute("INSERT INTO content_reminders(contentId,offsetMinutes,scheduledAt) VALUES(1,0,100)")
        self.rejected('DELETE FROM channels WHERE id=1')
        self.db.execute('DELETE FROM contents WHERE id=1')
        for table in ('checklists', 'content_media', 'content_reminders'):
            self.assertEqual(0, self.db.execute(f'SELECT COUNT(*) FROM {table}').fetchone()[0])
        self.assertEqual(1, self.db.execute('SELECT COUNT(*) FROM channels').fetchone()[0])

    def test_transaction_rollback(self):
        with self.assertRaises(sqlite3.IntegrityError):
            with self.db:
                self.db.execute("INSERT INTO contents(channelId,contentType,title,targetDate,createdAt,updatedAt) VALUES(1,'SHORTS','Rollback','2026-12-15',1,1)")
                self.db.execute("INSERT INTO checklists(contentId,taskName) VALUES(999,'Fail')")
        self.assertEqual(1, self.db.execute('SELECT COUNT(*) FROM contents').fetchone()[0])

    def test_nullability_defaults_and_description(self):
        row = self.db.execute('SELECT caption,description,hashtags,status,views,isSample,scheduledAt,timeZoneId FROM contents').fetchone()
        self.assertEqual(('', '', '', 'PLANNING', 0, 0, None, None), row)
        self.rejected('UPDATE contents SET title=NULL WHERE id=1')


if __name__ == '__main__':
    print(f'Host SQLite {sqlite3.sqlite_version}; exported Room DDL only, Android NOT RUN', flush=True)
    unittest.main(verbosity=2)
