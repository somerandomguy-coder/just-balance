/// Money is always whole cents, never a double.
String formatCents(int cents) {
  final dollars = (cents.abs() ~/ 100).toString().replaceAllMapped(
    RegExp(r'\B(?=(\d{3})+$)'),
    (_) => ',',
  );
  final rest = (cents.abs() % 100).toString().padLeft(2, '0');
  return '${cents < 0 ? '−' : ''}\$$dollars.$rest';
}

/// Reads what someone typed, like `1,234.5` or `-20`. Null if it isn't an amount.
int? parseCents(String input) {
  final clean = input.replaceAll(RegExp(r'[\s$,]'), '').replaceAll('−', '-');
  final match = RegExp(r'^(-?)(\d{1,12})(?:\.(\d{0,2}))?$').firstMatch(clean);
  if (match == null) return null;
  final cents =
      int.parse(match[2]!) * 100 + int.parse((match[3] ?? '').padRight(2, '0'));
  return match[1] == '-' ? -cents : cents;
}

String formatWhen(DateTime at, DateTime now) {
  const months = [
    'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', //
    'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec',
  ];
  final hour = at.hour % 12 == 0 ? 12 : at.hour % 12;
  final minute = at.minute.toString().padLeft(2, '0');
  final time = '$hour:$minute ${at.hour < 12 ? 'am' : 'pm'}';
  bool sameDay(DateTime other) =>
      at.year == other.year && at.month == other.month && at.day == other.day;
  if (sameDay(now)) return 'today, $time';
  if (sameDay(DateTime(now.year, now.month, now.day - 1))) {
    return 'yesterday, $time';
  }
  final year = at.year == now.year ? '' : ' ${at.year}';
  return '${at.day} ${months[at.month - 1]}$year, $time';
}
