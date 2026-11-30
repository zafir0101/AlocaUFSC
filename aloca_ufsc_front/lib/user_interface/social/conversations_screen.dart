import 'package:flutter/material.dart';

import '../../main.dart';
import '../../models/message_model.dart';
import '../../models/notification_model.dart';
import '../../theme.dart';
import 'social_actions.dart';

/// Histórico de conversas do usuário autenticado.
class ConversationsScreen extends StatefulWidget {
  const ConversationsScreen({super.key});

  @override
  State<ConversationsScreen> createState() => _ConversationsScreenState();
}

class _ConversationsScreenState extends State<ConversationsScreen> {
  List<Conversation> _conversations = [];
  bool _loading = true;
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() {
      _loading = _conversations.isEmpty;
      _error = null;
    });
    try {
      final result = await appState.fetchConversations();
      if (!mounted) return;
      setState(() {
        if (result.isError) {
          _error = 'Não foi possível carregar suas conversas.';
        } else {
          _conversations = result.data ?? [];
        }
        _loading = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _error = errorMessage(e);
        _loading = false;
      });
    }
  }

  Future<void> _open(Conversation c) async {
    await openChat(
      context,
      eventId: c.eventId,
      eventTitle: c.eventTitle,
      otherUserId: c.otherUserId,
      otherUserName: c.otherUserName,
    );
    _load();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Conversas')),
      body: _buildBody(),
    );
  }

  Widget _buildBody() {
    if (_loading) return const Center(child: CircularProgressIndicator());

    if (_error != null) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(_error!, textAlign: TextAlign.center),
              const SizedBox(height: 16),
              OutlinedButton.icon(onPressed: _load, icon: const Icon(Icons.refresh), label: const Text('Tentar novamente')),
            ],
          ),
        ),
      );
    }

    if (_conversations.isEmpty) {
      return RefreshIndicator(
        onRefresh: _load,
        child: ListView(
          children: const [
            SizedBox(height: 120),
            Icon(Icons.forum_outlined, size: 72, color: AppColors.textSecondary),
            SizedBox(height: 16),
            Text(
              'Nenhuma conversa ainda',
              textAlign: TextAlign.center,
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.w600),
            ),
            Padding(
              padding: EdgeInsets.fromLTRB(32, 8, 32, 0),
              child: Text(
                'Toque no ícone de conversa em uma publicação para falar com o organizador do evento.',
                textAlign: TextAlign.center,
                style: TextStyle(color: AppColors.textSecondary),
              ),
            ),
          ],
        ),
      );
    }

    return RefreshIndicator(
      onRefresh: _load,
      child: ListView.separated(
        padding: const EdgeInsets.symmetric(vertical: 8),
        itemCount: _conversations.length,
        separatorBuilder: (_, __) => const Divider(height: 1, indent: 76, color: AppColors.border),
        itemBuilder: (_, i) => _ConversationTile(conversation: _conversations[i], onTap: () => _open(_conversations[i])),
      ),
    );
  }
}

class _ConversationTile extends StatelessWidget {
  final Conversation conversation;
  final VoidCallback onTap;

  const _ConversationTile({required this.conversation, required this.onTap});

  @override
  Widget build(BuildContext context) {
    final c = conversation;
    final unread = c.unreadCount > 0;
    final initial = c.otherUserName.isEmpty ? '?' : c.otherUserName.characters.first.toUpperCase();

    return ListTile(
      onTap: onTap,
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
      leading: CircleAvatar(
        radius: 24,
        backgroundColor: AppColors.secondaryBlue,
        child: Text(initial, style: const TextStyle(color: AppColors.mainBlue, fontWeight: FontWeight.w700, fontSize: 18)),
      ),
      title: Row(
        children: [
          Flexible(
            child: Text(
              c.otherUserName,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(fontWeight: unread ? FontWeight.w700 : FontWeight.w600),
            ),
          ),
          const SizedBox(width: 6),
          Text(
            c.organizer ? 'Participante' : 'Organizador',
            style: const TextStyle(fontSize: 12, color: AppColors.textSecondary),
          ),
        ],
      ),
      subtitle: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            c.eventTitle,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: const TextStyle(fontSize: 12, color: AppColors.mainBlue),
          ),
          Text(
            '${c.lastMessageMine ? 'Você: ' : ''}${c.lastMessage}',
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: TextStyle(
              color: unread ? AppColors.textPrimary : AppColors.textSecondary,
              fontWeight: unread ? FontWeight.w600 : FontWeight.normal,
            ),
          ),
        ],
      ),
      trailing: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          Text(formatRelativeTime(c.lastMessageAt), style: const TextStyle(fontSize: 12, color: AppColors.textSecondary)),
          const SizedBox(height: 4),
          if (unread)
            Badge(
              backgroundColor: AppColors.mainBlue,
              label: Text(c.unreadCount > 99 ? '99+' : '${c.unreadCount}'),
            ),
        ],
      ),
    );
  }
}
