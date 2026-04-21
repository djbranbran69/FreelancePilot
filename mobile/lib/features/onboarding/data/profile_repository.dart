import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/api/api_client.dart';
import '../../../shared/models/profile.dart';

final profileRepositoryProvider = Provider<ProfileRepository>((ref) {
  return ProfileRepository(ref.watch(dioProvider));
});

class ProfileRepository {
  final Dio _dio;
  ProfileRepository(this._dio);

  Future<Profile?> fetch() async {
    try {
      final res = await _dio.get<Map<String, dynamic>>('/api/profile');
      return Profile.fromJson(res.data!);
    } on DioException catch (e) {
      if (e.response?.statusCode == 404) return null;
      rethrow;
    }
  }

  Future<Profile> upsert({
    required LegalStatus legalStatus,
    required ActivityCategory activityCategory,
    required double defaultDailyRate,
    required double chargesRate,
    required double incomeTaxRate,
    required bool vatLiable,
    required DateTime activityStartDate,
  }) async {
    final res = await _dio.post<Map<String, dynamic>>(
      '/api/profile',
      data: {
        'legalStatus': legalStatus.apiValue,
        'activityCategory': activityCategory.apiValue,
        'defaultDailyRate': defaultDailyRate,
        'chargesRate': chargesRate,
        'incomeTaxRate': incomeTaxRate,
        'vatLiable': vatLiable,
        'activityStartDate':
            '${activityStartDate.year.toString().padLeft(4, '0')}-${activityStartDate.month.toString().padLeft(2, '0')}-${activityStartDate.day.toString().padLeft(2, '0')}',
      },
    );
    return Profile.fromJson(res.data!);
  }
}

final profileProvider = FutureProvider<Profile?>((ref) {
  return ref.watch(profileRepositoryProvider).fetch();
});
