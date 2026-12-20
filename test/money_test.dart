import 'package:flutter_test/flutter_test.dart';
import 'package:just_balance/money.dart';

void main() {
  test('formats cents', () {
    expect(formatCents(0), r'$0.00');
    expect(formatCents(123456789), r'$1,234,567.89');
    expect(formatCents(-50), r'−$0.50');
  });

  test('reads typed amounts exactly', () {
    expect(parseCents('1234.56'), 123456);
    expect(parseCents(r' $1,234.5 '), 123450);
    expect(parseCents('20.'), 2000);
    expect(parseCents('-20'), -2000);
    expect(parseCents('0.29'), 29);
    for (final bad in ['', 'abc', '1.234', '1.2.3', '--5', '.']) {
      expect(parseCents(bad), isNull, reason: bad);
    }
  });

  test('describes times', () {
    final now = DateTime(2027, 1, 1, 9);
    expect(formatWhen(DateTime(2027, 1, 1, 0, 5), now), 'today, 12:05 am');
    expect(
      formatWhen(DateTime(2026, 12, 31, 15, 42), now),
      'yesterday, 3:42 pm',
    );
    expect(formatWhen(DateTime(2026, 12, 3, 12), now), '3 Dec 2026, 12:00 pm');
  });
}
