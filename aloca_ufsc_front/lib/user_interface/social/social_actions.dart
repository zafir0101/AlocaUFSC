import 'package:flutter/material.dart';

import '../../main.dart';
import '../../widgets.dart';
import 'chat_screen.dart';

String errorMessage(Object e) => e.toString().replaceFirst('Exception: ', '');

/// Inscreve o usuário no evento e mostra o resultado. Retorna `true` se deu certo.
Future<bool> registerWithFeedback(BuildContext context, String eventId) async {
  try {
    final result = await appState.registerInEvent(eventId);
    if (!context.mounted) return false;
    if (result.isError) {
      showToast(context, 'Sua sessão expirou. Entre novamente.');
      return false;
    }
    showToast(context, 'Inscrição realizada!');
    return true;
  } catch (e) {
    if (context.mounted) showToast(context, errorMessage(e));
    return false;
  }
}

/// Pede confirmação, remove a inscrição e mostra o resultado. Retorna `true` se deu certo.
Future<bool> confirmAndUnregister(BuildContext context, {required String eventId, required String eventTitle}) async {
  final confirmed = await showDialog<bool>(
    context: context,
    builder: (context) => AlertDialog(
      title: const Text('Remover inscrição?'),
      content: Text('Você deixará de participar do evento "$eventTitle".'),
      actions: [
        TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Voltar')),
        TextButton(
          onPressed: () => Navigator.pop(context, true),
          style: TextButton.styleFrom(foregroundColor: Colors.red),
          child: const Text('Remover'),
        ),
      ],
    ),
  );
  if (confirmed != true || !context.mounted) return false;

  try {
    final result = await appState.unregisterFromEvent(eventId);
    if (!context.mounted) return false;
    if (result.isError) {
      showToast(context, 'Sua sessão expirou. Entre novamente.');
      return false;
    }
    showToast(context, 'Inscrição removida.');
    return true;
  } catch (e) {
    if (context.mounted) showToast(context, errorMessage(e));
    return false;
  }
}

Future<void> openChat(
  BuildContext context, {
  required String eventId,
  required String eventTitle,
  required String otherUserId,
  required String otherUserName,
}) {
  return Navigator.of(context, rootNavigator: true).push(
    MaterialPageRoute(
      builder: (_) => ChatScreen(
        eventId: eventId,
        eventTitle: eventTitle,
        otherUserId: otherUserId,
        otherUserName: otherUserName,
      ),
    ),
  );
}
