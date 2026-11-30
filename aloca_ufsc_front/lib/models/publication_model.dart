/// Publicação do feed. Não tem criador próprio: o organizador vem do evento.
class Publication {
  final String id;
  final String title;
  final String description;
  final String? photoUrl;
  final DateTime createdAt;

  final String eventId;
  final String eventTitle;
  final String eventDescription;
  final DateTime start;
  final DateTime end;
  final String? venueName;
  final String organizerId;
  final String organizerName;
  final int registrationCount;

  /// Se o usuário autenticado está inscrito no evento.
  final bool registered;

  /// Se o usuário autenticado é o organizador do evento.
  final bool mine;

  Publication({
    required this.id,
    required this.title,
    required this.description,
    this.photoUrl,
    required this.createdAt,
    required this.eventId,
    required this.eventTitle,
    required this.eventDescription,
    required this.start,
    required this.end,
    this.venueName,
    required this.organizerId,
    required this.organizerName,
    required this.registrationCount,
    required this.registered,
    required this.mine,
  });

  Publication copyWith({bool? registered, int? registrationCount}) {
    return Publication(
      id: id,
      title: title,
      description: description,
      photoUrl: photoUrl,
      createdAt: createdAt,
      eventId: eventId,
      eventTitle: eventTitle,
      eventDescription: eventDescription,
      start: start,
      end: end,
      venueName: venueName,
      organizerId: organizerId,
      organizerName: organizerName,
      registrationCount: registrationCount ?? this.registrationCount,
      registered: registered ?? this.registered,
      mine: mine,
    );
  }

  factory Publication.fromJson(Map<String, dynamic> json) {
    return Publication(
      id: json['id'],
      title: json['title'] ?? '',
      description: json['description'] ?? '',
      photoUrl: json['photoUrl'],
      createdAt: DateTime.parse(json['createdAt']),
      eventId: json['eventId'],
      eventTitle: json['eventTitle'] ?? '',
      eventDescription: json['eventDescription'] ?? '',
      start: DateTime.parse(json['start']),
      end: DateTime.parse(json['end']),
      venueName: json['venueName'],
      organizerId: json['organizerId'],
      organizerName: json['organizerName'] ?? '',
      registrationCount: (json['registrationCount'] as num?)?.toInt() ?? 0,
      registered: json['registered'] ?? false,
      mine: json['mine'] ?? false,
    );
  }
}

class PublicationRequest {
  final String eventId;
  final String title;
  final String description;
  final String? photoUrl;

  PublicationRequest({
    required this.eventId,
    required this.title,
    required this.description,
    this.photoUrl,
  });

  Map<String, dynamic> toJson() {
    return {
      'eventId': eventId,
      'title': title,
      'description': description,
      'photoUrl': photoUrl,
    };
  }
}
