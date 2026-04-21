import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../shared/models/mission.dart';
import '../../../shared/utils/formatters.dart';
import '../data/missions_repository.dart';

class MissionsScreen extends ConsumerWidget {
  const MissionsScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final async = ref.watch(missionsListProvider);
    return Scaffold(
      appBar: AppBar(title: const Text('Missions')),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => context.push('/missions/new'),
        icon: const Icon(Icons.add),
        label: const Text('Nouvelle mission'),
      ),
      body: async.when(
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (e, _) => _Error(onRetry: () => ref.invalidate(missionsListProvider)),
        data: (missions) {
          if (missions.isEmpty) {
            return const _Empty();
          }
          return RefreshIndicator(
            onRefresh: () async => ref.invalidate(missionsListProvider),
            child: ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: missions.length,
              separatorBuilder: (_, __) => const SizedBox(height: 8),
              itemBuilder: (_, i) => _MissionTile(mission: missions[i]),
            ),
          );
        },
      ),
    );
  }
}

class _MissionTile extends StatelessWidget {
  final Mission mission;
  const _MissionTile({required this.mission});

  @override
  Widget build(BuildContext context) {
    return Card(
      child: ListTile(
        contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        title: Text(mission.clientName, style: const TextStyle(fontWeight: FontWeight.w600)),
        subtitle: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('${formatCurrency(mission.dailyRate, compact: true)} × ${mission.plannedDays.toStringAsFixed(1)} j'),
            const SizedBox(height: 4),
            Row(children: [
              _StatusChip(status: mission.status),
              if (mission.expectedPaymentDate != null) ...[
                const SizedBox(width: 8),
                Text(formatDate(mission.expectedPaymentDate!),
                    style: Theme.of(context).textTheme.bodySmall),
              ],
            ]),
          ],
        ),
        trailing: Text(
          formatCurrency(mission.status == MissionStatus.paid
              ? mission.realizedRevenue
              : mission.forecastedRevenue),
          style: const TextStyle(fontWeight: FontWeight.w600),
        ),
        onTap: () => context.push('/missions/${mission.id}'),
      ),
    );
  }
}

class _StatusChip extends StatelessWidget {
  final MissionStatus status;
  const _StatusChip({required this.status});

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final color = switch (status) {
      MissionStatus.draft => scheme.secondaryContainer,
      MissionStatus.inProgress => scheme.primaryContainer,
      MissionStatus.invoiced => scheme.tertiaryContainer,
      MissionStatus.paid => scheme.primary,
      MissionStatus.cancelled => scheme.errorContainer,
    };
    final onColor = switch (status) {
      MissionStatus.paid => scheme.onPrimary,
      _ => scheme.onSurface,
    };
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
      decoration: BoxDecoration(color: color, borderRadius: BorderRadius.circular(6)),
      child: Text(status.label, style: TextStyle(color: onColor, fontSize: 12, fontWeight: FontWeight.w500)),
    );
  }
}

class _Empty extends StatelessWidget {
  const _Empty();
  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            const Icon(Icons.work_outline, size: 64),
            const SizedBox(height: 16),
            Text('Aucune mission', style: Theme.of(context).textTheme.titleMedium),
            const SizedBox(height: 8),
            const Text('Ajoutez votre première mission pour commencer.',
                textAlign: TextAlign.center),
          ],
        ),
      ),
    );
  }
}

class _Error extends StatelessWidget {
  final VoidCallback onRetry;
  const _Error({required this.onRetry});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          const Text('Erreur de chargement'),
          const SizedBox(height: 12),
          FilledButton(onPressed: onRetry, child: const Text('Réessayer')),
        ],
      ),
    );
  }
}
