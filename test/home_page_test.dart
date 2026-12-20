import 'package:flutter/services.dart';
import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:just_balance/main.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  const channel = MethodChannel('just_balance');
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
  late Map<String, Object?> ledger;
  late List<MethodCall> calls;

  setUp(() {
    calls = [];
    ledger = {
      'balanceCents': null,
      'updatedAt': null,
      'watching': true,
      'entries': <Object?>[],
    };
    messenger.setMockMethodCallHandler(channel, (call) async {
      calls.add(call);
      return call.method == 'ledger' ? ledger : null;
    });
  });

  Map<String, Object?> entry(String kind, int? cents, String text) => {
    'at': DateTime.now().millisecondsSinceEpoch,
    'kind': kind,
    'cents': cents,
    'text': text,
  };

  testWidgets('asks for the balance first', (tester) async {
    await tester.pumpWidget(const JustBalanceApp());
    await tester.pumpAndSettle();
    await tester.tap(find.text('Set your balance'));
    await tester.pumpAndSettle();
    expect(find.text('What was missed? (optional)'), findsNothing);

    await tester.enterText(find.byType(EditableText), 'lots');
    await tester.tap(find.text('Save'));
    await tester.pumpAndSettle();
    expect(find.text('Enter an amount like 1234.56'), findsOneWidget);

    await tester.enterText(find.byType(EditableText), '100.50');
    await tester.tap(find.text('Save'));
    await tester.pumpAndSettle();
    final saved = calls.singleWhere((c) => c.method == 'setBalance');
    expect(saved.arguments, {'cents': 10050, 'note': ''});
  });

  testWidgets('shows the number and the log, then a correction', (
    tester,
  ) async {
    ledger = {
      'balanceCents': 70100,
      'updatedAt': DateTime.now().millisecondsSinceEpoch,
      'watching': true,
      'entries': [
        entry('uncounted', null, r'Something new $9.00'),
        entry('in', 1234, 'Paid'),
        entry('correction', -35000, 'rent'),
        entry('start', 100000, ''),
      ],
    };
    await tester.pumpWidget(const JustBalanceApp());
    await tester.pumpAndSettle();
    expect(find.text(r'$701.00'), findsOneWidget);
    expect(find.text('Not counted'), findsOneWidget);
    expect(find.text('?'), findsOneWidget);
    expect(find.text(r'+$12.34'), findsOneWidget);
    expect(find.text(r'−$350.00'), findsOneWidget);
    expect(find.text(r'$1,000.00'), findsOneWidget);
    expect(find.text('Not watching your alerts'), findsNothing);

    await tester.tap(find.text(r'$701.00'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(EditableText).first, '650');
    await tester.enterText(find.byType(EditableText).last, ' coffee ');
    await tester.tap(find.text('Save'));
    await tester.pumpAndSettle();
    final saved = calls.singleWhere((c) => c.method == 'setBalance');
    expect(saved.arguments, {'cents': 65000, 'note': 'coffee'});
  });

  testWidgets('warns when it cannot read alerts', (tester) async {
    ledger['watching'] = false;
    await tester.pumpWidget(const JustBalanceApp());
    await tester.pumpAndSettle();
    await tester.tap(find.text('Turn on'));
    await tester.pumpAndSettle();
    expect(calls.map((c) => c.method), contains('openAccessSettings'));
  });
}
