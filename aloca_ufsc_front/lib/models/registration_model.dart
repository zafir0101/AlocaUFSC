import 'event_model.dart';

class Registration {
  final String id;
  final String eventId;
  final DateTime registeredAt;
  final String organizerId;
  final Event event;

  Registration({
    required this.id,
    required this.eventId,
    required this.registeredAt,
    required this.organizerId,
    required this.event,
  });

  factory Registration.fromJson(Map<String, dynamic> json) {
    return Registration(
      id: json['id'],
      eventId: json['eventId'],
      registeredAt: DateTime.parse(json['registeredAt']),
      organizerId: json['organizerId'],
      event: Event.fromJson(json['event']),
    );
  }
}
