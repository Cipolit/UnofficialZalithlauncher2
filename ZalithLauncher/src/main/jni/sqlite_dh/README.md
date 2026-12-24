sqlite-jdbc 3.55.0.0 NativeDB.c (https://github.com/xerial/sqlite-jdbc) and the SQLite 3.55.0 amalgamation
(https://github.com/sqlite/sqlite, public domain, `make sqlite3.c`), unmodified except that NativeDB.c is renamed
from org.sqlite to dh_sqlite to match the copy shaded into Distant Horizons. NativeDB.h is `javac -h` output.
