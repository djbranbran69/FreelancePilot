import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../shared/models/profile.dart';
import '../data/profile_repository.dart';

class OnboardingScreen extends ConsumerStatefulWidget {
  const OnboardingScreen({super.key});

  @override
  ConsumerState<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends ConsumerState<OnboardingScreen> {
  final _formKey = GlobalKey<FormState>();
  LegalStatus _legalStatus = LegalStatus.microEntrepreneur;
  ActivityCategory _category = ActivityCategory.bicServices;
  final _dailyRateCtrl = TextEditingController(text: '500');
  final _chargesRateCtrl = TextEditingController(text: '22');
  final _incomeTaxRateCtrl = TextEditingController(text: '2.2');
  bool _vatLiable = false;
  DateTime _startDate = DateTime(DateTime.now().year, 1, 1);
  bool _saving = false;
  String? _error;

  @override
  void dispose() {
    _dailyRateCtrl.dispose();
    _chargesRateCtrl.dispose();
    _incomeTaxRateCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Bienvenue')),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Form(
            key: _formKey,
            child: ListView(
              children: [
                Text('Paramétrons votre profil', style: Theme.of(context).textTheme.titleLarge),
                const SizedBox(height: 20),
                DropdownButtonFormField<LegalStatus>(
                  value: _legalStatus,
                  decoration: const InputDecoration(labelText: 'Statut juridique'),
                  items: LegalStatus.values
                      .map((s) => DropdownMenuItem(value: s, child: Text(s.label)))
                      .toList(),
                  onChanged: (v) => setState(() => _legalStatus = v!),
                ),
                const SizedBox(height: 16),
                DropdownButtonFormField<ActivityCategory>(
                  value: _category,
                  decoration: const InputDecoration(labelText: 'Catégorie d\'activité'),
                  items: ActivityCategory.values
                      .map((c) => DropdownMenuItem(value: c, child: Text(c.label)))
                      .toList(),
                  onChanged: (v) => setState(() => _category = v!),
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _dailyRateCtrl,
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  decoration: const InputDecoration(labelText: 'TJM (€)', suffixText: '€'),
                  validator: _numberValidator,
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _chargesRateCtrl,
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  decoration: const InputDecoration(labelText: 'Taux de charges', suffixText: '%'),
                  validator: _numberValidator,
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _incomeTaxRateCtrl,
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  decoration: const InputDecoration(labelText: 'Versement libératoire', suffixText: '%'),
                ),
                const SizedBox(height: 16),
                SwitchListTile(
                  value: _vatLiable,
                  onChanged: (v) => setState(() => _vatLiable = v),
                  title: const Text('Assujetti à la TVA'),
                  contentPadding: EdgeInsets.zero,
                ),
                ListTile(
                  contentPadding: EdgeInsets.zero,
                  title: const Text('Date de début d\'activité'),
                  subtitle: Text('${_startDate.day}/${_startDate.month}/${_startDate.year}'),
                  trailing: const Icon(Icons.calendar_today_outlined),
                  onTap: _pickDate,
                ),
                if (_error != null) ...[
                  const SizedBox(height: 8),
                  Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error)),
                ],
                const SizedBox(height: 24),
                FilledButton(
                  onPressed: _saving ? null : _submit,
                  child: _saving
                      ? const SizedBox(height: 20, width: 20, child: CircularProgressIndicator(strokeWidth: 2))
                      : const Text('Enregistrer et continuer'),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Future<void> _pickDate() async {
    final picked = await showDatePicker(
      context: context,
      initialDate: _startDate,
      firstDate: DateTime(2015),
      lastDate: DateTime.now(),
    );
    if (picked != null) setState(() => _startDate = picked);
  }

  String? _numberValidator(String? v) {
    final parsed = double.tryParse((v ?? '').replaceAll(',', '.'));
    if (parsed == null || parsed < 0) return 'Valeur invalide';
    return null;
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      await ref.read(profileRepositoryProvider).upsert(
            legalStatus: _legalStatus,
            activityCategory: _category,
            defaultDailyRate: double.parse(_dailyRateCtrl.text.replaceAll(',', '.')),
            chargesRate: double.parse(_chargesRateCtrl.text.replaceAll(',', '.')) / 100,
            incomeTaxRate: double.parse(_incomeTaxRateCtrl.text.replaceAll(',', '.')) / 100,
            vatLiable: _vatLiable,
            activityStartDate: _startDate,
          );
      ref.invalidate(profileProvider);
      if (!mounted) return;
      context.go('/dashboard');
    } catch (e) {
      setState(() => _error = 'Impossible d\'enregistrer : vérifiez votre connexion.');
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }
}
