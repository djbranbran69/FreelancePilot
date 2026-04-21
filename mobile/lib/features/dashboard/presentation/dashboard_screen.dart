import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../shared/models/dashboard.dart';
import '../../../shared/utils/formatters.dart';
import '../../auth/application/auth_controller.dart';
import '../../onboarding/data/profile_repository.dart';
import '../data/dashboard_repository.dart';

class DashboardScreen extends ConsumerWidget {
  const DashboardScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final profile = ref.watch(profileProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Dashboard'),
        actions: [
          IconButton(
            tooltip: 'Se déconnecter',
            icon: const Icon(Icons.logout),
            onPressed: () => ref.read(authControllerProvider.notifier).logout(),
          ),
        ],
      ),
      body: profile.when(
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (e, _) => _buildDashboard(context, ref),
        data: (p) {
          if (p == null) {
            return _NoProfile(onStart: () => context.go('/onboarding'));
          }
          return _buildDashboard(context, ref);
        },
      ),
    );
  }

  Widget _buildDashboard(BuildContext context, WidgetRef ref) {
    final async = ref.watch(dashboardProvider);
    return RefreshIndicator(
      onRefresh: () async {
        ref.invalidate(dashboardProvider);
        await ref.read(dashboardProvider.future);
      },
      child: async.when(
        loading: () => ListView(children: const [SizedBox(height: 200), Center(child: CircularProgressIndicator())]),
        error: (e, _) => ListView(
          padding: const EdgeInsets.all(24),
          children: [const SizedBox(height: 80), const Center(child: Text('Erreur de chargement'))],
        ),
        data: (snapshot) => ListView(
          padding: const EdgeInsets.all(16),
          children: [
            _PrimaryCard(
              label: 'Net disponible',
              amount: snapshot.netAvailable,
              subtitle: 'Après provision de charges',
            ),
            const SizedBox(height: 12),
            Row(children: [
              Expanded(child: _MetricCard(label: 'CA encaissé', value: snapshot.cashedRevenue, icon: Icons.savings_outlined)),
              const SizedBox(width: 12),
              Expanded(child: _MetricCard(label: 'CA prévisionnel', value: snapshot.forecastedRevenue, icon: Icons.trending_up)),
            ]),
            const SizedBox(height: 12),
            _MetricCard(
              label: 'Charges estimées',
              value: snapshot.estimatedCharges,
              icon: Icons.account_balance_outlined,
              fullWidth: true,
            ),
            const SizedBox(height: 24),
            _CeilingCard(snapshot: snapshot),
          ],
        ),
      ),
    );
  }
}

class _PrimaryCard extends StatelessWidget {
  final String label;
  final double amount;
  final String subtitle;
  const _PrimaryCard({required this.label, required this.amount, required this.subtitle});

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: scheme.primary,
        borderRadius: BorderRadius.circular(20),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(label, style: TextStyle(color: scheme.onPrimary.withOpacity(0.8))),
          const SizedBox(height: 8),
          Text(
            formatCurrency(amount),
            style: TextStyle(
              color: scheme.onPrimary,
              fontSize: 36,
              fontWeight: FontWeight.w700,
            ),
          ),
          const SizedBox(height: 4),
          Text(subtitle, style: TextStyle(color: scheme.onPrimary.withOpacity(0.8))),
        ],
      ),
    );
  }
}

class _MetricCard extends StatelessWidget {
  final String label;
  final double value;
  final IconData icon;
  const _MetricCard({required this.label, required this.value, required this.icon, bool fullWidth = false});

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(children: [
              Icon(icon, size: 18),
              const SizedBox(width: 6),
              Text(label, style: Theme.of(context).textTheme.bodyMedium),
            ]),
            const SizedBox(height: 8),
            Text(formatCurrency(value),
                style: const TextStyle(fontSize: 22, fontWeight: FontWeight.w600)),
          ],
        ),
      ),
    );
  }
}

class _CeilingCard extends StatelessWidget {
  final DashboardSnapshot snapshot;
  const _CeilingCard({required this.snapshot});

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Plafond micro', style: Theme.of(context).textTheme.titleMedium),
            const SizedBox(height: 8),
            Text(
              '${formatCurrency(snapshot.cashedRevenue, compact: true)} / ${formatCurrency(snapshot.microCeiling, compact: true)}',
            ),
            const SizedBox(height: 12),
            ClipRRect(
              borderRadius: BorderRadius.circular(6),
              child: LinearProgressIndicator(
                value: snapshot.ceilingUsageRatio.clamp(0.0, 1.0),
                minHeight: 10,
              ),
            ),
            const SizedBox(height: 6),
            Text('${formatPercent(snapshot.ceilingUsageRatio)} utilisé',
                style: Theme.of(context).textTheme.bodySmall),
          ],
        ),
      ),
    );
  }
}

class _NoProfile extends StatelessWidget {
  final VoidCallback onStart;
  const _NoProfile({required this.onStart});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('Configurons votre profil', style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 12),
            const Text('Indiquez votre statut, TJM et taux de charges pour voir votre cockpit.',
                textAlign: TextAlign.center),
            const SizedBox(height: 24),
            FilledButton(onPressed: onStart, child: const Text('Démarrer')),
          ],
        ),
      ),
    );
  }
}
