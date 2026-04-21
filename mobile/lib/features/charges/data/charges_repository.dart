import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/api/api_client.dart';
import '../../../shared/models/charges_simulation.dart';

final chargesRepositoryProvider = Provider<ChargesRepository>((ref) {
  return ChargesRepository(ref.watch(dioProvider));
});

class ChargesRepository {
  final Dio _dio;
  ChargesRepository(this._dio);

  Future<ChargesSimulation> simulate({double? customRevenue}) async {
    final res = await _dio.get<Map<String, dynamic>>(
      '/api/charges/simulation',
      queryParameters: customRevenue == null ? null : {'revenue': customRevenue},
    );
    return ChargesSimulation.fromJson(res.data!);
  }
}
