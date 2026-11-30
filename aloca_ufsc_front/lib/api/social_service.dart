import 'dart:convert';
import 'package:http/http.dart' as http;

import 'api_helpers.dart';
import '../models/api_model.dart';
import '../models/auth_model.dart';
import '../models/event_model.dart';
import '../models/message_model.dart';
import '../models/publication_model.dart';
import '../models/registration_model.dart';

const String baseUrl = 'http://10.0.2.2:8080/api/social';
const String eventsUrl = 'http://10.0.2.2:8080/api/events';

/// Erros de sessão viram [ApiError] (o [AppState] renova o token ou faz logout).
/// Um 403 com `mensagem` no corpo é uma regra de negócio negada pelo domínio
/// (ex.: conversa de terceiros), e não sessão inválida: nesse caso lança a mensagem.
ApiError? _sessionError(http.Response response) {
  if (response.statusCode == 401) return ApiError.expiredAccessToken;
  if (response.statusCode == 403 && !_hasDomainMessage(response)) return ApiError.invalidSession;
  return null;
}

bool _hasDomainMessage(http.Response response) {
  try {
    final body = decodeBody(response);
    return body is Map && body['mensagem'] != null;
  } catch (_) {
    return false;
  }
}

Result<T, ApiError> _handle<T>(http.Response response, T Function(http.Response) parse, String fallback) {
  if (response.statusCode >= 200 && response.statusCode < 300) {
    return Result.ok(parse(response));
  }
  final sessionError = _sessionError(response);
  if (sessionError != null) return Result.error(sessionError);
  throw apiError(response, fallback);
}

List<T> _parseList<T>(http.Response response, T Function(Map<String, dynamic>) fromJson) {
  final List<dynamic> body = decodeBody(response);
  return body.map((json) => fromJson(json as Map<String, dynamic>)).toList();
}

// ------------------------------------------------------------------ Feed

ApiRequest<List<Publication>> fetchFeed(String? query, AccessToken accessToken) async {
  final uri = Uri.parse('$baseUrl/feed').replace(
    queryParameters: (query == null || query.trim().isEmpty) ? null : {'q': query.trim()},
  );
  final response = await http.get(uri, headers: getHeaders(accessToken));
  return _handle(response, (r) => _parseList(r, Publication.fromJson), 'Erro ao carregar o feed.');
}

ApiRequest<Publication> createPublication(PublicationRequest request, AccessToken accessToken) async {
  final response = await http.post(
    Uri.parse('$baseUrl/publications'),
    headers: getHeaders(accessToken),
    body: jsonEncode(request.toJson()),
  );
  return _handle(response, (r) => Publication.fromJson(decodeBody(r)), 'Erro ao criar a publicação.');
}

ApiRequest<List<Event>> fetchPublishableEvents(AccessToken accessToken) async {
  final response = await http.get(Uri.parse('$baseUrl/publications/eligible-events'), headers: getHeaders(accessToken));
  return _handle(response, (r) => _parseList(r, Event.fromJson), 'Erro ao carregar seus eventos.');
}

// ------------------------------------------------------------- Inscrições

ApiRequest<Registration> registerInEvent(String eventId, AccessToken accessToken) async {
  final response = await http.post(Uri.parse('$eventsUrl/$eventId/registration'), headers: getHeaders(accessToken));
  return _handle(response, (r) => Registration.fromJson(decodeBody(r)), 'Erro ao realizar a inscrição.');
}

ApiRequest<void> unregisterFromEvent(String eventId, AccessToken accessToken) async {
  final response = await http.delete(Uri.parse('$eventsUrl/$eventId/registration'), headers: getHeaders(accessToken));
  return _handle(response, (_) {}, 'Erro ao remover a inscrição.');
}

ApiRequest<List<Registration>> fetchMyRegistrations(AccessToken accessToken) async {
  final response = await http.get(Uri.parse('$eventsUrl/registrations'), headers: getHeaders(accessToken));
  return _handle(response, (r) => _parseList(r, Registration.fromJson), 'Erro ao carregar suas inscrições.');
}

// -------------------------------------------------------------- Mensagens

ApiRequest<List<Conversation>> fetchConversations(AccessToken accessToken) async {
  final response = await http.get(Uri.parse('$baseUrl/conversations'), headers: getHeaders(accessToken));
  return _handle(response, (r) => _parseList(r, Conversation.fromJson), 'Erro ao carregar as conversas.');
}

ApiRequest<List<Message>> fetchConversation(String eventId, String otherUserId, AccessToken accessToken) async {
  final response = await http.get(
    Uri.parse('$baseUrl/conversations/$eventId/$otherUserId'),
    headers: getHeaders(accessToken),
  );
  return _handle(response, (r) => _parseList(r, Message.fromJson), 'Erro ao carregar a conversa.');
}

ApiRequest<void> markConversationAsRead(String eventId, String otherUserId, AccessToken accessToken) async {
  final response = await http.patch(
    Uri.parse('$baseUrl/conversations/$eventId/$otherUserId/read'),
    headers: getHeaders(accessToken),
  );
  return _handle(response, (_) {}, 'Erro ao confirmar a leitura.');
}

ApiRequest<Message> sendMessage(String eventId, String recipientId, String content, AccessToken accessToken) async {
  final response = await http.post(
    Uri.parse('$baseUrl/messages'),
    headers: getHeaders(accessToken),
    body: jsonEncode({'eventId': eventId, 'recipientId': recipientId, 'content': content}),
  );
  return _handle(response, (r) => Message.fromJson(decodeBody(r)), 'Erro ao enviar a mensagem.');
}

ApiRequest<int> fetchUnreadMessagesCount(AccessToken accessToken) async {
  final response = await http.get(Uri.parse('$baseUrl/messages/unread-count'), headers: getHeaders(accessToken));
  return _handle(response, (r) => (decodeBody(r)['naoLidas'] as num).toInt(), 'Erro ao contar mensagens.');
}
