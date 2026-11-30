class Message {
  final String id;
  final String eventId;
  final String senderId;
  final String senderName;
  final String recipientId;
  final String content;
  final DateTime sentAt;
  final bool read;

  /// Se a mensagem foi enviada pelo usuário autenticado.
  final bool mine;

  Message({
    required this.id,
    required this.eventId,
    required this.senderId,
    required this.senderName,
    required this.recipientId,
    required this.content,
    required this.sentAt,
    required this.read,
    required this.mine,
  });

  factory Message.fromJson(Map<String, dynamic> json) {
    return Message(
      id: json['id'],
      eventId: json['eventId'],
      senderId: json['senderId'],
      senderName: json['senderName'] ?? '',
      recipientId: json['recipientId'],
      content: json['content'] ?? '',
      sentAt: DateTime.parse(json['sentAt']),
      read: json['read'] ?? false,
      mine: json['mine'] ?? false,
    );
  }
}

/// Resumo de um chat: mensagens entre o organizador e um participante sobre um evento.
class Conversation {
  final String eventId;
  final String eventTitle;
  final String otherUserId;
  final String otherUserName;

  /// Se o usuário autenticado é o organizador do evento desta conversa.
  final bool organizer;
  final String lastMessage;
  final DateTime lastMessageAt;
  final bool lastMessageMine;
  final int unreadCount;

  Conversation({
    required this.eventId,
    required this.eventTitle,
    required this.otherUserId,
    required this.otherUserName,
    required this.organizer,
    required this.lastMessage,
    required this.lastMessageAt,
    required this.lastMessageMine,
    required this.unreadCount,
  });

  factory Conversation.fromJson(Map<String, dynamic> json) {
    return Conversation(
      eventId: json['eventId'],
      eventTitle: json['eventTitle'] ?? '',
      otherUserId: json['otherUserId'],
      otherUserName: json['otherUserName'] ?? '',
      organizer: json['organizer'] ?? false,
      lastMessage: json['lastMessage'] ?? '',
      lastMessageAt: DateTime.parse(json['lastMessageAt']),
      lastMessageMine: json['lastMessageMine'] ?? false,
      unreadCount: (json['unreadCount'] as num?)?.toInt() ?? 0,
    );
  }
}
