import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/api/api_client.dart';
import '../../../shared/models/user.dart';

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return AuthRepository(ref.watch(dioProvider));
});

class AuthRepository {
  final Dio _dio;
  AuthRepository(this._dio);

  Future<AuthResult> register({
    required String email,
    required String password,
    String? fullName,
  }) async {
    final res = await _dio.post<Map<String, dynamic>>(
      '/api/auth/register',
      data: {'email': email, 'password': password, if (fullName != null) 'fullName': fullName},
    );
    return AuthResult.fromJson(res.data!);
  }

  Future<AuthResult> login({required String email, required String password}) async {
    final res = await _dio.post<Map<String, dynamic>>(
      '/api/auth/login',
      data: {'email': email, 'password': password},
    );
    return AuthResult.fromJson(res.data!);
  }
}

class AuthResult {
  final String token;
  final int expiresInSeconds;
  final AppUser user;

  const AuthResult({required this.token, required this.expiresInSeconds, required this.user});

  factory AuthResult.fromJson(Map<String, dynamic> json) => AuthResult(
        token: json['token'] as String,
        expiresInSeconds: (json['expiresInSeconds'] as num).toInt(),
        user: AppUser.fromJson(json['user'] as Map<String, dynamic>),
      );
}
