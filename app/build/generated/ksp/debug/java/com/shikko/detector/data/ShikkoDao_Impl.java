package com.shikko.detector.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ShikkoDao_Impl implements ShikkoDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ShikkoSession> __insertionAdapterOfShikkoSession;

  private final EntityInsertionAdapter<ShikkoEvent> __insertionAdapterOfShikkoEvent;

  private final EntityDeletionOrUpdateAdapter<ShikkoSession> __updateAdapterOfShikkoSession;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSession;

  private final SharedSQLiteStatement __preparedStmtOfDeleteEventsForSession;

  public ShikkoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfShikkoSession = new EntityInsertionAdapter<ShikkoSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `shikko_sessions` (`id`,`timestamp`,`durationSeconds`,`correctReps`,`incorrectReps`,`averageScore`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ShikkoSession entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindLong(3, entity.getDurationSeconds());
        statement.bindLong(4, entity.getCorrectReps());
        statement.bindLong(5, entity.getIncorrectReps());
        statement.bindDouble(6, entity.getAverageScore());
        statement.bindString(7, entity.getNotes());
      }
    };
    this.__insertionAdapterOfShikkoEvent = new EntityInsertionAdapter<ShikkoEvent>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `shikko_events` (`id`,`sessionId`,`timestamp`,`eventType`,`score`,`feedback`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ShikkoEvent entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSessionId());
        statement.bindLong(3, entity.getTimestamp());
        statement.bindString(4, __EventType_enumToString(entity.getEventType()));
        statement.bindDouble(5, entity.getScore());
        statement.bindString(6, entity.getFeedback());
      }
    };
    this.__updateAdapterOfShikkoSession = new EntityDeletionOrUpdateAdapter<ShikkoSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `shikko_sessions` SET `id` = ?,`timestamp` = ?,`durationSeconds` = ?,`correctReps` = ?,`incorrectReps` = ?,`averageScore` = ?,`notes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ShikkoSession entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindLong(3, entity.getDurationSeconds());
        statement.bindLong(4, entity.getCorrectReps());
        statement.bindLong(5, entity.getIncorrectReps());
        statement.bindDouble(6, entity.getAverageScore());
        statement.bindString(7, entity.getNotes());
        statement.bindLong(8, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteSession = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM shikko_sessions WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteEventsForSession = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM shikko_events WHERE sessionId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertSession(final ShikkoSession session,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfShikkoSession.insertAndReturnId(session);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertEvent(final ShikkoEvent event, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfShikkoEvent.insertAndReturnId(event);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSession(final ShikkoSession session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfShikkoSession.handle(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSession(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSession.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteSession.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteEventsForSession(final long sessionId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteEventsForSession.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, sessionId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteEventsForSession.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ShikkoSession>> getAllSessions() {
    final String _sql = "SELECT * FROM shikko_sessions ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"shikko_sessions"}, new Callable<List<ShikkoSession>>() {
      @Override
      @NonNull
      public List<ShikkoSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfCorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "correctReps");
          final int _cursorIndexOfIncorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "incorrectReps");
          final int _cursorIndexOfAverageScore = CursorUtil.getColumnIndexOrThrow(_cursor, "averageScore");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<ShikkoSession> _result = new ArrayList<ShikkoSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ShikkoSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getInt(_cursorIndexOfDurationSeconds);
            final int _tmpCorrectReps;
            _tmpCorrectReps = _cursor.getInt(_cursorIndexOfCorrectReps);
            final int _tmpIncorrectReps;
            _tmpIncorrectReps = _cursor.getInt(_cursorIndexOfIncorrectReps);
            final float _tmpAverageScore;
            _tmpAverageScore = _cursor.getFloat(_cursorIndexOfAverageScore);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new ShikkoSession(_tmpId,_tmpTimestamp,_tmpDurationSeconds,_tmpCorrectReps,_tmpIncorrectReps,_tmpAverageScore,_tmpNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ShikkoSession>> getRecentSessions(final int limit) {
    final String _sql = "SELECT * FROM shikko_sessions ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"shikko_sessions"}, new Callable<List<ShikkoSession>>() {
      @Override
      @NonNull
      public List<ShikkoSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfCorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "correctReps");
          final int _cursorIndexOfIncorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "incorrectReps");
          final int _cursorIndexOfAverageScore = CursorUtil.getColumnIndexOrThrow(_cursor, "averageScore");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<ShikkoSession> _result = new ArrayList<ShikkoSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ShikkoSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getInt(_cursorIndexOfDurationSeconds);
            final int _tmpCorrectReps;
            _tmpCorrectReps = _cursor.getInt(_cursorIndexOfCorrectReps);
            final int _tmpIncorrectReps;
            _tmpIncorrectReps = _cursor.getInt(_cursorIndexOfIncorrectReps);
            final float _tmpAverageScore;
            _tmpAverageScore = _cursor.getFloat(_cursorIndexOfAverageScore);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new ShikkoSession(_tmpId,_tmpTimestamp,_tmpDurationSeconds,_tmpCorrectReps,_tmpIncorrectReps,_tmpAverageScore,_tmpNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getSessionById(final long id,
      final Continuation<? super ShikkoSession> $completion) {
    final String _sql = "SELECT * FROM shikko_sessions WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ShikkoSession>() {
      @Override
      @Nullable
      public ShikkoSession call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfCorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "correctReps");
          final int _cursorIndexOfIncorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "incorrectReps");
          final int _cursorIndexOfAverageScore = CursorUtil.getColumnIndexOrThrow(_cursor, "averageScore");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final ShikkoSession _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getInt(_cursorIndexOfDurationSeconds);
            final int _tmpCorrectReps;
            _tmpCorrectReps = _cursor.getInt(_cursorIndexOfCorrectReps);
            final int _tmpIncorrectReps;
            _tmpIncorrectReps = _cursor.getInt(_cursorIndexOfIncorrectReps);
            final float _tmpAverageScore;
            _tmpAverageScore = _cursor.getFloat(_cursorIndexOfAverageScore);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _result = new ShikkoSession(_tmpId,_tmpTimestamp,_tmpDurationSeconds,_tmpCorrectReps,_tmpIncorrectReps,_tmpAverageScore,_tmpNotes);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalSessionCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM shikko_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalCorrectReps(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT SUM(correctReps) FROM shikko_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalIncorrectReps(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT SUM(incorrectReps) FROM shikko_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getOverallAverageScore(final Continuation<? super Float> $completion) {
    final String _sql = "SELECT AVG(averageScore) FROM shikko_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Float>() {
      @Override
      @Nullable
      public Float call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Float _result;
          if (_cursor.moveToFirst()) {
            final Float _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getFloat(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getBestSession(final Continuation<? super ShikkoSession> $completion) {
    final String _sql = "SELECT * FROM shikko_sessions ORDER BY averageScore DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ShikkoSession>() {
      @Override
      @Nullable
      public ShikkoSession call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfCorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "correctReps");
          final int _cursorIndexOfIncorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "incorrectReps");
          final int _cursorIndexOfAverageScore = CursorUtil.getColumnIndexOrThrow(_cursor, "averageScore");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final ShikkoSession _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getInt(_cursorIndexOfDurationSeconds);
            final int _tmpCorrectReps;
            _tmpCorrectReps = _cursor.getInt(_cursorIndexOfCorrectReps);
            final int _tmpIncorrectReps;
            _tmpIncorrectReps = _cursor.getInt(_cursorIndexOfIncorrectReps);
            final float _tmpAverageScore;
            _tmpAverageScore = _cursor.getFloat(_cursorIndexOfAverageScore);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _result = new ShikkoSession(_tmpId,_tmpTimestamp,_tmpDurationSeconds,_tmpCorrectReps,_tmpIncorrectReps,_tmpAverageScore,_tmpNotes);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalPracticeSeconds(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT SUM(durationSeconds) FROM shikko_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getEventsForSession(final long sessionId,
      final Continuation<? super List<ShikkoEvent>> $completion) {
    final String _sql = "SELECT * FROM shikko_events WHERE sessionId = ? ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ShikkoEvent>>() {
      @Override
      @NonNull
      public List<ShikkoEvent> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfFeedback = CursorUtil.getColumnIndexOrThrow(_cursor, "feedback");
          final List<ShikkoEvent> _result = new ArrayList<ShikkoEvent>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ShikkoEvent _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSessionId;
            _tmpSessionId = _cursor.getLong(_cursorIndexOfSessionId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final EventType _tmpEventType;
            _tmpEventType = __EventType_stringToEnum(_cursor.getString(_cursorIndexOfEventType));
            final float _tmpScore;
            _tmpScore = _cursor.getFloat(_cursorIndexOfScore);
            final String _tmpFeedback;
            _tmpFeedback = _cursor.getString(_cursorIndexOfFeedback);
            _item = new ShikkoEvent(_tmpId,_tmpSessionId,_tmpTimestamp,_tmpEventType,_tmpScore,_tmpFeedback);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ShikkoSession>> getSessionsInRange(final long startTime, final long endTime) {
    final String _sql = "\n"
            + "        SELECT * FROM shikko_sessions \n"
            + "        WHERE timestamp >= ? AND timestamp <= ? \n"
            + "        ORDER BY timestamp DESC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, startTime);
    _argIndex = 2;
    _statement.bindLong(_argIndex, endTime);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"shikko_sessions"}, new Callable<List<ShikkoSession>>() {
      @Override
      @NonNull
      public List<ShikkoSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfCorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "correctReps");
          final int _cursorIndexOfIncorrectReps = CursorUtil.getColumnIndexOrThrow(_cursor, "incorrectReps");
          final int _cursorIndexOfAverageScore = CursorUtil.getColumnIndexOrThrow(_cursor, "averageScore");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<ShikkoSession> _result = new ArrayList<ShikkoSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ShikkoSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getInt(_cursorIndexOfDurationSeconds);
            final int _tmpCorrectReps;
            _tmpCorrectReps = _cursor.getInt(_cursorIndexOfCorrectReps);
            final int _tmpIncorrectReps;
            _tmpIncorrectReps = _cursor.getInt(_cursorIndexOfIncorrectReps);
            final float _tmpAverageScore;
            _tmpAverageScore = _cursor.getFloat(_cursorIndexOfAverageScore);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new ShikkoSession(_tmpId,_tmpTimestamp,_tmpDurationSeconds,_tmpCorrectReps,_tmpIncorrectReps,_tmpAverageScore,_tmpNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __EventType_enumToString(@NonNull final EventType _value) {
    switch (_value) {
      case CORRECT_STEP: return "CORRECT_STEP";
      case INCORRECT_STEP: return "INCORRECT_STEP";
      case GOOD_POSTURE: return "GOOD_POSTURE";
      case BAD_POSTURE: return "BAD_POSTURE";
      case CORRECT_WEIGHT_DISTRIBUTION: return "CORRECT_WEIGHT_DISTRIBUTION";
      case INCORRECT_WEIGHT_DISTRIBUTION: return "INCORRECT_WEIGHT_DISTRIBUTION";
      case SESSION_START: return "SESSION_START";
      case SESSION_END: return "SESSION_END";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private EventType __EventType_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "CORRECT_STEP": return EventType.CORRECT_STEP;
      case "INCORRECT_STEP": return EventType.INCORRECT_STEP;
      case "GOOD_POSTURE": return EventType.GOOD_POSTURE;
      case "BAD_POSTURE": return EventType.BAD_POSTURE;
      case "CORRECT_WEIGHT_DISTRIBUTION": return EventType.CORRECT_WEIGHT_DISTRIBUTION;
      case "INCORRECT_WEIGHT_DISTRIBUTION": return EventType.INCORRECT_WEIGHT_DISTRIBUTION;
      case "SESSION_START": return EventType.SESSION_START;
      case "SESSION_END": return EventType.SESSION_END;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
