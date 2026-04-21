import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/api/api_client.dart';
import '../../../shared/models/alert.dart';

final alertsRepositoryProvider = Provider<AlertsRepository>((ref) {
  return AlertsRepository(ref.watch(dioProvider));
});

class AlertsRepository {
  final Dio _dio;
  AlertsRepository(this._dio);

  Future<List<AppAlert>> list() async {
    final res = await _dio.get<List<dynamic>>('/api/alerts');
    return (res.data ?? []).map((a) => AppAlert.fromJson(a as Map<String, dynamic>)).toList();
  }
}

final alertsProvider = FutureProvider<List<AppAlert>>((ref) {
  return ref.watch(alertsRepositoryProvider).list();
});
