import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../shared/models/charges_simulation.dart';
import '../../../shared/utils/formatters.dart';
import '../data/charges_repository.dart';

class ChargesScreen extends ConsumerStatefulWidget {
  const ChargesScreen({super.key});

  @override
  ConsumerState<ChargesScreen> createState() => _ChargesScreenState();
}

class _ChargesScreenState extends ConsumerState<ChargesScreen> {
  final _revenueCtrl = TextEditingController();
  ChargesSimulation? _result;
  bool _loading = true;
  String? _error;

  @override
  void initState() {
    super.initState();
    _run();
  }

  @override
  void dispose() {
    _revenueCtrl.dispose();
    super.dispose();
  }

  Future<void> _run({double? customRevenue}) async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final sim = await ref.read(chargesRepositoryProvider).simulate(customRevenue: customRevenue);
      setState(() => _result = sim);
    } catch (_) {
      setState(() => _error = 'Simulation indisponible. Vérifiez votre profil.');
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Charges')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('Simulateur personnalisé',
                        style: Theme.of(context).textTheme.titleMedium),
                    const SizedBox(height: 8),
                    const Text('Laissez vide pour simuler sur votre CA encaissé.'),
                    const SizedBox(height: 12),
                    TextField(
                      controller: _revenueCtrl,
                      keyboardType: const TextInputType.numberWithOptions(decimal: true),
                      decoration: const InputDecoration(
                        labelText: 'CA à simuler',
                        suffixText: '€',
                      ),
                    ),
                    const SizedBox(height: 12),
                    FilledButton(
                      onPressed: () {
                        final raw = _revenueCtrl.text.replaceAll(',', '.').trim();
                        _run(customRevenue: raw.isEmpty ? null : double.tryParse(raw));
                      },
                      child: const Text('Calculer'),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            if (_loading) const Center(child: Padding(padding: EdgeInsets.all(24), child: CircularProgressIndicator()))
            else if (_error != null) Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error))
            else if (_result != null) _ResultCard(sim: _result!),
          ],
        ),
      ),
    );
  }
}

class _ResultCard extends StatelessWidget {
  final ChargesSimulation sim;
  const _ResultCard({required this.sim});

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('CA simulé : ${formatCurrency(sim.revenueBase)}',
                style: Theme.of(context).textTheme.titleMedium),
            const Divider(height: 24),
            _line(context, 'URSSAF (${formatPercent(sim.urssafRate)})', sim.urssafAmount),
            _line(context, 'Impôt (${formatPercent(sim.incomeTaxRate)})', sim.incomeTaxAmount),
            _line(context, 'Provision CFE', sim.cfeProvision),
            const Divider(height: 24),
            _line(context, 'À mettre de côté', sim.totalProvision, bold: true, color: scheme.error),
            const SizedBox(height: 4),
            _line(context, 'Net après charges', sim.netAfterCharges, bold: true, color: scheme.primary),
          ],
        ),
      ),
    );
  }

  Widget _line(BuildContext context, String label, double value, {bool bold = false, Color? color}) {
    final style = TextStyle(
      fontWeight: bold ? FontWeight.w700 : FontWeight.w500,
      color: color,
      fontSize: bold ? 16 : 14,
    );
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: style),
          Text(formatCurrency(value), style: style),
        ],
      ),
    );
  }
}
