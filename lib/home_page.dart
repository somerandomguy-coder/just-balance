import 'package:flutter/material.dart';

import 'ledger.dart';
import 'money.dart';

/// The whole app: the number, when it last changed, and the log behind it.
class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  final _bridge = Bridge();
  late final AppLifecycleListener _lifecycle;
  Ledger? _ledger;

  @override
  void initState() {
    super.initState();
    _lifecycle = AppLifecycleListener(onResume: _refresh);
    _bridge.onChanged(_refresh);
    _refresh();
  }

  @override
  void dispose() {
    _lifecycle.dispose();
    super.dispose();
  }

  Future<void> _refresh() async {
    final ledger = await _bridge.ledger();
    if (mounted) setState(() => _ledger = ledger);
  }

  Future<void> _askBalance() async {
    final answer = await showDialog<(int, String)>(
      context: context,
      builder: (_) => BalanceDialog(firstTime: _ledger?.balanceCents == null),
    );
    if (answer == null) return;
    await _bridge.setBalance(answer.$1, answer.$2);
    await _refresh();
  }

  @override
  Widget build(BuildContext context) {
    final ledger = _ledger;
    if (ledger == null) return const Scaffold();
    return Scaffold(
      body: SafeArea(
        child: CustomScrollView(
          slivers: [
            if (!ledger.watching)
              SliverToBoxAdapter(
                child: _AccessBanner(onTurnOn: _bridge.openAccessSettings),
              ),
            SliverToBoxAdapter(
              child: _Balance(ledger: ledger, onTap: _askBalance),
            ),
            if (ledger.entries.isEmpty)
              const SliverToBoxAdapter(
                child: Padding(
                  padding: EdgeInsets.all(24),
                  child: Text(
                    'New CommBank alerts will show up here.',
                    textAlign: TextAlign.center,
                  ),
                ),
              ),
            SliverList.builder(
              itemCount: ledger.entries.length,
              itemBuilder: (_, i) => _EntryTile(ledger.entries[i]),
            ),
          ],
        ),
      ),
    );
  }
}

class _Balance extends StatelessWidget {
  const _Balance({required this.ledger, required this.onTap});

  final Ledger ledger;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final text = Theme.of(context).textTheme;
    final balance = ledger.balanceCents;
    final updatedAt = ledger.updatedAt;
    return InkWell(
      onTap: onTap,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 56),
        child: Column(
          children: [
            FittedBox(
              child: Text(
                balance == null ? 'Set your balance' : formatCents(balance),
                style: balance == null
                    ? text.headlineMedium
                    : text.displayLarge,
              ),
            ),
            const SizedBox(height: 8),
            Text(
              balance == null || updatedAt == null
                  ? 'Tap to enter how much is in your account now'
                  : 'Updated ${formatWhen(updatedAt, DateTime.now())}. '
                        'Tap to correct.',
              textAlign: TextAlign.center,
              style: text.bodyMedium,
            ),
          ],
        ),
      ),
    );
  }
}

class _AccessBanner extends StatelessWidget {
  const _AccessBanner({required this.onTurnOn});

  final VoidCallback onTurnOn;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Card(
      margin: const EdgeInsets.fromLTRB(16, 16, 16, 0),
      color: colors.errorContainer,
      child: ListTile(
        textColor: colors.onErrorContainer,
        title: const Text('Not watching your alerts'),
        subtitle: const Text(
          'Allow notification access. Only CommBank alerts are read, '
          'and nothing leaves this phone.',
        ),
        trailing: TextButton(onPressed: onTurnOn, child: const Text('Turn on')),
      ),
    );
  }
}

class _EntryTile extends StatelessWidget {
  const _EntryTile(this.entry);

  final Entry entry;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final cents = entry.cents;
    final sign = cents != null && cents > 0 && entry.kind != EntryKind.start
        ? '+'
        : '';
    final when = formatWhen(entry.at, DateTime.now());
    return ListTile(
      title: Text(entry.kind.label),
      subtitle: Text(entry.text.isEmpty ? when : '${entry.text}\n$when'),
      isThreeLine: entry.text.isNotEmpty,
      trailing: Text(
        cents == null ? '?' : '$sign${formatCents(cents)}',
        style: theme.textTheme.titleMedium?.copyWith(
          color: entry.kind == EntryKind.moneyIn
              ? theme.colorScheme.primary
              : null,
        ),
      ),
    );
  }
}

/// Asks for the real balance. Pops with the cents and the note.
class BalanceDialog extends StatefulWidget {
  const BalanceDialog({super.key, required this.firstTime});

  final bool firstTime;

  @override
  State<BalanceDialog> createState() => _BalanceDialogState();
}

class _BalanceDialogState extends State<BalanceDialog> {
  final _amount = TextEditingController();
  final _note = TextEditingController();
  String? _error;

  @override
  void dispose() {
    _amount.dispose();
    _note.dispose();
    super.dispose();
  }

  void _save() {
    final cents = parseCents(_amount.text);
    if (cents == null) {
      setState(() => _error = 'Enter an amount like 1234.56');
    } else {
      Navigator.pop(context, (cents, _note.text.trim()));
    }
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: const Text('How much is in your account now?'),
      content: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: _amount,
              autofocus: true,
              keyboardType: const TextInputType.numberWithOptions(
                decimal: true,
                signed: true,
              ),
              decoration: InputDecoration(prefixText: r'$ ', errorText: _error),
              onSubmitted: (_) => _save(),
            ),
            if (!widget.firstTime)
              TextField(
                controller: _note,
                textCapitalization: TextCapitalization.sentences,
                decoration: const InputDecoration(
                  labelText: 'What was missed? (optional)',
                ),
                onSubmitted: (_) => _save(),
              ),
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.pop(context),
          child: const Text('Cancel'),
        ),
        FilledButton(onPressed: _save, child: const Text('Save')),
      ],
    );
  }
}
