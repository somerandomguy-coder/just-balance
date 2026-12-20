import 'package:flutter/services.dart';

/// Kinds match `Ledger.kt`, which works everything out so the widget and this
/// screen can never disagree.
enum EntryKind {
  moneyIn('Money in'),
  moneyOut('Money out'),
  uncounted('Not counted'),
  start('Starting balance'),
  correction('Correction');

  const EntryKind(this.label);
  final String label;

  static EntryKind parse(String kind) => switch (kind) {
    'in' => moneyIn,
    'out' => moneyOut,
    'start' => start,
    'correction' => correction,
    _ => uncounted,
  };
}

class Entry {
  const Entry({
    required this.at,
    required this.kind,
    required this.cents,
    required this.text,
  });

  Entry.fromMap(Map<Object?, Object?> map)
    : at = DateTime.fromMillisecondsSinceEpoch(map['at']! as int),
      kind = EntryKind.parse(map['kind']! as String),
      cents = map['cents'] as int?,
      text = map['text']! as String;

  final DateTime at;
  final EntryKind kind;
  final int? cents;
  final String text;
}

class Ledger {
  const Ledger({
    required this.balanceCents,
    required this.updatedAt,
    required this.watching,
    required this.entries,
  });

  Ledger.fromMap(Map<Object?, Object?> map)
    : balanceCents = map['balanceCents'] as int?,
      updatedAt = map['updatedAt'] == null
          ? null
          : DateTime.fromMillisecondsSinceEpoch(map['updatedAt']! as int),
      watching = map['watching']! as bool,
      entries = [
        for (final entry in map['entries']! as List<Object?>)
          Entry.fromMap(entry! as Map<Object?, Object?>),
      ];

  final int? balanceCents;
  final DateTime? updatedAt;

  /// Whether Android lets us read notifications.
  final bool watching;

  /// Newest first.
  final List<Entry> entries;
}

/// Talks to `MainActivity.kt`.
class Bridge {
  static const _channel = MethodChannel('just_balance');

  void onChanged(void Function() callback) {
    _channel.setMethodCallHandler((call) async {
      if (call.method == 'changed') callback();
    });
  }

  Future<Ledger> ledger() async => Ledger.fromMap(
    (await _channel.invokeMapMethod<Object?, Object?>('ledger'))!,
  );

  Future<void> setBalance(int cents, String note) =>
      _channel.invokeMethod<void>('setBalance', {'cents': cents, 'note': note});

  Future<void> openAccessSettings() =>
      _channel.invokeMethod<void>('openAccessSettings');
}
