import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../shared/models/mission.dart';
import '../data/missions_repository.dart';

class MissionEditScreen extends ConsumerStatefulWidget {
  final String? missionId;
  const MissionEditScreen({super.key, this.missionId});

  @override
  ConsumerState<MissionEditScreen> createState() => _MissionEditScreenState();
}

class _MissionEditScreenState extends ConsumerState<MissionEditScreen> {
  final _formKey = GlobalKey<FormState>();
  final _clientCtrl = TextEditingController();
  final _dailyRateCtrl = TextEditingController();
  final _plannedDaysCtrl = TextEditingController();
  final _completedDaysCtrl = TextEditingController(text: '0');
  final _notesCtrl = TextEditingController();
  DateTime? _expectedPayment;
  MissionStatus _status = MissionStatus.draft;
  bool _loading = true;
  bool _saving = false;
  String? _error;

  bool get _isEdit => widget.missionId != null;

  @override
  void initState() {
    super.initState();
    _loadIfNeeded();
  }

  Future<void> _loadIfNeeded() async {
    if (!_isEdit) {
      setState(() => _loading = false);
      return;
    }
    try {
      final m = await ref.read(missionsRepositoryProvider).get(widget.missionId!);
      _clientCtrl.text = m.clientName;
      _dailyRateCtrl.text = m.dailyRate.toString();
      _plannedDaysCtrl.text = m.plannedDays.toString();
      _completedDaysCtrl.text = m.completedDays.toString();
      _notesCtrl.text = m.notes ?? '';
      _expectedPayment = m.expectedPaymentDate;
      _status = m.status;
    } catch (e) {
      _error = 'Chargement impossible';
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  void dispose() {
    _clientCtrl.dispose();
    _dailyRateCtrl.dispose();
    _plannedDaysCtrl.dispose();
    _completedDaysCtrl.dispose();
    _notesCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }
    return Scaffold(
      appBar: AppBar(
        title: Text(_isEdit ? 'Modifier la mission' : 'Nouvelle mission'),
        actions: [
          if (_isEdit)
            IconButton(
              onPressed: _delete,
              icon: const Icon(Icons.delete_outline),
            ),
        ],
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Form(
            key: _formKey,
            child: ListView(
              children: [
                TextFormField(
                  controller: _clientCtrl,
                  decoration: const InputDecoration(labelText: 'Client'),
                  validator: (v) => (v == null || v.trim().isEmpty) ? 'Requis' : null,
                ),
                const SizedBox(height: 16),
                Row(children: [
                  Expanded(
                    child: TextFormField(
                      controller: _dailyRateCtrl,
                      keyboardType: const TextInputType.numberWithOptions(decimal: true),
                      decoration: const InputDecoration(labelText: 'TJM', suffixText: '€'),
                      validator: _positive,
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: TextFormField(
                      controller: _plannedDaysCtrl,
                      keyboardType: const TextInputType.numberWithOptions(decimal: true),
                      decoration: const InputDecoration(labelText: 'Jours prévus'),
                      validator: _positive,
                    ),
                  ),
                ]),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _completedDaysCtrl,
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  decoration: const InputDecoration(labelText: 'Jours réalisés'),
                  validator: _positive,
                ),
                const SizedBox(height: 16),
                DropdownButtonFormField<MissionStatus>(
                  value: _status,
                  decoration: const InputDecoration(labelText: 'Statut'),
                  items: MissionStatus.values
                      .map((s) => DropdownMenuItem(value: s, child: Text(s.label)))
                      .toList(),
                  onChanged: (v) => setState(() => _status = v!),
                ),
                const SizedBox(height: 16),
                ListTile(
                  contentPadding: EdgeInsets.zero,
                  title: const Text('Date de paiement estimée'),
                  subtitle: Text(_expectedPayment == null
                      ? 'Non définie'
                      : '${_expectedPayment!.day}/${_expectedPayment!.month}/${_expectedPayment!.year}'),
                  trailing: const Icon(Icons.calendar_today_outlined),
                  onTap: _pickDate,
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _notesCtrl,
                  maxLines: 3,
                  decoration: const InputDecoration(labelText: 'Notes'),
                ),
                if (_error != null) ...[
                  const SizedBox(height: 12),
                  Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error)),
                ],
                const SizedBox(height: 24),
                FilledButton(
                  onPressed: _saving ? null : _submit,
                  child: _saving
                      ? const SizedBox(height: 20, width: 20, child: CircularProgressIndicator(strokeWidth: 2))
                      : Text(_isEdit ? 'Enregistrer' : 'Créer'),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Future<void> _pickDate() async {
    final now = DateTime.now();
    final picked = await showDatePicker(
      context: context,
      initialDate: _expectedPayment ?? now,
      firstDate: now.subtract(const Duration(days: 365)),
      lastDate: now.add(const Duration(days: 365 * 2)),
    );
    if (picked != null) setState(() => _expectedPayment = picked);
  }

  String? _positive(String? v) {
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
      final input = MissionInput(
        clientName: _clientCtrl.text.trim(),
        dailyRate: double.parse(_dailyRateCtrl.text.replaceAll(',', '.')),
        plannedDays: double.parse(_plannedDaysCtrl.text.replaceAll(',', '.')),
        completedDays: double.parse(_completedDaysCtrl.text.replaceAll(',', '.')),
        expectedPaymentDate: _expectedPayment,
        status: _status,
        notes: _notesCtrl.text.trim(),
      );
      final repo = ref.read(missionsRepositoryProvider);
      if (_isEdit) {
        await repo.update(widget.missionId!, input);
      } else {
        await repo.create(input);
      }
      ref.invalidate(missionsListProvider);
      if (!mounted) return;
      context.pop();
    } catch (e) {
      setState(() => _error = 'Enregistrement impossible.');
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  Future<void> _delete() async {
    final confirm = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Supprimer la mission ?'),
        content: const Text('Cette action est irréversible.'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: const Text('Annuler')),
          FilledButton(onPressed: () => Navigator.pop(ctx, true), child: const Text('Supprimer')),
        ],
      ),
    );
    if (confirm != true) return;
    try {
      await ref.read(missionsRepositoryProvider).delete(widget.missionId!);
      ref.invalidate(missionsListProvider);
      if (mounted) context.pop();
    } catch (_) {
      if (mounted) setState(() => _error = 'Suppression impossible.');
    }
  }
}
