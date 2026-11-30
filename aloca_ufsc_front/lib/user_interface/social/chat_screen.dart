import 'dart:async';

import 'package:flutter/material.dart';

import '../../main.dart';
import '../../models/event_model.dart';
import '../../models/message_model.dart';
import '../../theme.dart';
import '../../widgets.dart';
import 'social_actions.dart';

/// Conversa privada entre o organizador de um evento e um participante.
class ChatScreen extends StatefulWidget {
  final String eventId;
  final String eventTitle;
  final String otherUserId;
  final String otherUserName;

  const ChatScreen({
    super.key,
    required this.eventId,
    required this.eventTitle,
    required this.otherUserId,
    required this.otherUserName,
  });

  @override
  State<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends State<ChatScreen> {
  static const _pollInterval = Duration(seconds: 5);
  static const _maxLength = 2000;

  final _input = TextEditingController();
  List<Message> _messages = [];
  bool _loading = true;
  bool _sending = false;
  String? _error;
  Timer? _poll;

  @override
  void initState() {
    super.initState();
    _load();
    _poll = Timer.periodic(_pollInterval, (_) => _load(silent: true));
  }

  @override
  void dispose() {
    _poll?.cancel();
    _input.dispose();
    super.dispose();
  }

  Future<void> _load({bool silent = false}) async {
    try {
      final result = await appState.fetchConversation(widget.eventId, widget.otherUserId);
      if (!mounted) return;
      if (result.isError) {
        if (!silent) setState(() { _error = 'Não foi possível carregar a conversa.'; _loading = false; });
        return;
      }
      final messages = result.data ?? [];
      setState(() {
        _messages = messages;
        _error = null;
        _loading = false;
      });
      if (messages.any((m) => !m.mine && !m.read)) {
        appState.markConversationAsRead(widget.eventId, widget.otherUserId).ignore();
      }
    } catch (e) {
      if (!mounted || silent) return;
      setState(() { _error = errorMessage(e); _loading = false; });
    }
  }

  Future<void> _send() async {
    final text = _input.text.trim();
    if (text.isEmpty || _sending) return;

    setState(() => _sending = true);
    try {
      final result = await appState.sendMessage(widget.eventId, widget.otherUserId, text);
      if (!mounted) return;
      if (result.isError) {
        showToast(context, 'Sua sessão expirou. Entre novamente.');
      } else {
        _input.clear();
        setState(() => _messages = [..._messages, result.data!]);
      }
    } catch (e) {
      if (mounted) showToast(context, errorMessage(e));
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        titleSpacing: 0,
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(widget.otherUserName, style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w600)),
            Text(
              widget.eventTitle,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: const TextStyle(fontSize: 13, color: AppColors.textSecondary),
            ),
          ],
        ),
      ),
      body: Column(
        children: [
          Expanded(child: _buildMessages()),
          _buildComposer(),
        ],
      ),
    );
  }

  Widget _buildMessages() {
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

    if (_messages.isEmpty) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(32),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              const Icon(Icons.lock_outline, size: 40, color: AppColors.textSecondary),
              const SizedBox(height: 12),
              Text(
                'Envie a primeira mensagem para ${widget.otherUserName} sobre "${widget.eventTitle}".',
                textAlign: TextAlign.center,
                style: const TextStyle(fontSize: 15),
              ),
              const SizedBox(height: 6),
              const Text(
                'A conversa é privada: só vocês dois podem ver estas mensagens.',
                textAlign: TextAlign.center,
                style: TextStyle(color: AppColors.textSecondary),
              ),
            ],
          ),
        ),
      );
    }

    // Lista invertida: a mensagem mais recente fica junto ao campo de texto.
    final reversed = _messages.reversed.toList();
    return ListView.builder(
      reverse: true,
      padding: const EdgeInsets.fromLTRB(12, 12, 12, 4),
      itemCount: reversed.length,
      itemBuilder: (_, i) => _Bubble(message: reversed[i]),
    );
  }

  Widget _buildComposer() {
    return SafeArea(
      top: false,
      child: Container(
        padding: const EdgeInsets.fromLTRB(12, 8, 8, 8),
        decoration: const BoxDecoration(
          color: AppColors.surface,
          border: Border(top: BorderSide(color: AppColors.border)),
        ),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            Expanded(
              child: TextField(
                controller: _input,
                minLines: 1,
                maxLines: 4,
                maxLength: _maxLength,
                textCapitalization: TextCapitalization.sentences,
                decoration: InputDecoration(
                  hintText: 'Escreva uma mensagem',
                  counterText: '',
                  filled: true,
                  fillColor: AppColors.secondaryBlue,
                  isDense: true,
                  contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(22), borderSide: BorderSide.none),
                ),
              ),
            ),
            const SizedBox(width: 4),
            IconButton.filled(
              onPressed: _sending ? null : _send,
              tooltip: 'Enviar',
              style: IconButton.styleFrom(backgroundColor: AppColors.mainBlue),
              icon: _sending
                  ? const SizedBox(width: 18, height: 18, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white))
                  : const Icon(Icons.send_rounded, color: Colors.white),
            ),
          ],
        ),
      ),
    );
  }
}

class _Bubble extends StatelessWidget {
  final Message message;

  const _Bubble({required this.message});

  @override
  Widget build(BuildContext context) {
    final mine = message.mine;
    final foreground = mine ? Colors.white : AppColors.textPrimary;
    final meta = mine ? Colors.white70 : AppColors.textSecondary;

    return Align(
      alignment: mine ? Alignment.centerRight : Alignment.centerLeft,
      child: ConstrainedBox(
        constraints: BoxConstraints(maxWidth: MediaQuery.sizeOf(context).width * 0.78),
        child: Container(
          margin: const EdgeInsets.symmetric(vertical: 3),
          padding: const EdgeInsets.fromLTRB(12, 8, 12, 6),
          decoration: BoxDecoration(
            color: mine ? AppColors.mainBlue : AppColors.surfaceAlt,
            borderRadius: BorderRadius.only(
              topLeft: const Radius.circular(16),
              topRight: const Radius.circular(16),
              bottomLeft: Radius.circular(mine ? 16 : 4),
              bottomRight: Radius.circular(mine ? 4 : 16),
            ),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              Align(
                alignment: Alignment.centerLeft,
                child: Text(message.content, style: TextStyle(color: foreground, fontSize: 15)),
              ),
              const SizedBox(height: 2),
              Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(formatDateTime(message.sentAt), style: TextStyle(color: meta, fontSize: 11)),
                  if (mine) ...[
                    const SizedBox(width: 4),
                    // Confirmação de leitura: dois "checks" quando o destinatário leu.
                    Icon(message.read ? Icons.done_all : Icons.done, size: 14, color: meta),
                  ],
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
