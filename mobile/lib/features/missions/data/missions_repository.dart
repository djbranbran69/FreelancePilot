import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/api/api_client.dart';
import '../../../shared/models/mission.dart';

final missionsRepositoryProvider = Provider<MissionsRepository>((ref) {
  return MissionsRepository(ref.watch(dioProvider));
});

class MissionsRepository {
  final Dio _dio;
  MissionsRepository(this._dio);

  Future<List<Mission>> list() async {
    final res = await _dio.get<List<dynamic>>('/api/missions');
    return (res.data ?? []).map((m) => Mission.fromJson(m as Map<String, dynamic>)).toList();
  }

  Future<Mission> get(String id) async {
    final res = await _dio.get<Map<String, dynamic>>('/api/missions/$id');
    return Mission.fromJson(res.data!);
  }

  Future<Mission> create(MissionInput input) async {
    final res = await _dio.post<Map<String, dynamic>>('/api/missions', data: input.toJson());
    return Mission.fromJson(res.data!);
  }

  Future<Mission> update(String id, MissionInput input) async {
    final res = await _dio.put<Map<String, dynamic>>('/api/missions/$id', data: input.toJson());
    return Mission.fromJson(res.data!);
  }

  Future<void> delete(String id) => _dio.delete<void>('/api/missions/$id');
}

class MissionInput {
  final String clientName;
  final double dailyRate;
  final double plannedDays;
  final double completedDays;
  final DateTime? expectedPaymentDate;
  final MissionStatus status;
  final String? notes;

  const MissionInput({
    required this.clientName,
    required this.dailyRate,
    required this.plannedDays,
    required this.completedDays,
    required this.expectedPaymentDate,
    required this.status,
    required this.notes,
  });

  Map<String, dynamic> toJson() => {
        'clientName': clientName,
        'dailyRate': dailyRate,
        'plannedDays': plannedDays,
        'completedDays': completedDays,
        'expectedPaymentDate': expectedPaymentDate == null
            ? null
            : '${expectedPaymentDate!.year.toString().padLeft(4, '0')}-${expectedPaymentDate!.month.toString().padLeft(2, '0')}-${expectedPaymentDate!.day.toString().padLeft(2, '0')}',
        'status': status.apiValue,
        if (notes != null && notes!.isNotEmpty) 'notes': notes,
      };
}

final missionsListProvider = FutureProvider<List<Mission>>((ref) {
  return ref.watch(missionsRepositoryProvider).list();
});
