import 'package:flutter/material.dart';

import '../../main.dart';
import '../../theme.dart';
import 'conversations_screen.dart';

/// Ícone da tela home que abre o histórico de conversas, com o total de não lidas.
class ChatButton extends StatefulWidget {
  const ChatButton({super.key});

  @override
  State<ChatButton> createState() => _ChatButtonState();
}

class _ChatButtonState extends State<ChatButton> {
  int _unread = 0;

  @override
  void initState() {
    super.initState();
    _loadUnread();
  }

  Future<void> _loadUnread() async {
    try {
      final result = await appState.fetchUnreadMessagesCount();
      if (mounted && result.isOk) {
        setState(() => _unread = result.data ?? 0);
      }
    } catch (_) {}
  }

  Future<void> _open() async {
    await Navigator.of(context, rootNavigator: true).push(
      MaterialPageRoute(builder: (context) => const ConversationsScreen()),
    );
    _loadUnread();
  }

  @override
  Widget build(BuildContext context) {
    return IconButton(
      onPressed: _open,
      tooltip: 'Conversas',
      icon: Badge(
        isLabelVisible: _unread > 0,
        label: Text(_unread > 99 ? '99+' : '$_unread'),
        child: Icon(
          _unread > 0 ? Icons.chat_bubble : Icons.chat_bubble_outline,
          size: 24,
          color: AppColors.mainBlue,
        ),
      ),
    );
  }
}
