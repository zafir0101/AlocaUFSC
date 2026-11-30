import 'package:flutter/material.dart';

import 'event_detail_screen.dart';
import 'event_form_screen.dart';
import '../../models/event_model.dart';
import '../../models/registration_model.dart';
import '../../shell.dart';
import '../../theme.dart';
import '../../main.dart';
import '../social/social_actions.dart';

const int _homeTabIndex = 1;

class EventScreen extends StatefulWidget {
  const EventScreen({super.key});

  @override
  State<EventScreen> createState() => _EventScreenState();
}

class _EventScreenState extends State<EventScreen> {
  List<Event> _events = [];
  List<Registration> _registrations = [];
  final Set<String> _unregistering = {};
  bool _loading = true;
  String? _error;

  @override
  void initState() {
    super.initState();
    _loadEvents();
  }

  Future<void> _loadEvents() async {
    setState(() {
      _loading = true;
      _error = null;
    });

    try {
      final result = await appState.fetchMyEvents();
      final registrations = result.isError ? null : await appState.fetchMyRegistrations();
      if (!mounted) return;

      setState(() {
        if (result.isError) {
          _error = result.error.toString().replaceFirst('Exception: ', '');
        } else if (registrations!.isError) {
          _error = 'Não foi possível carregar suas inscrições.';
        } else {
          _events = result.data ?? [];
          _registrations = registrations.data ?? [];
        }
        _loading = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _error = e.toString().replaceFirst('Exception: ', '');
        _loading = false;
      });
    }
  }

  Future<void> _openCreateForm() async {
    await Navigator.of(context, rootNavigator: true).push<Event>(
      MaterialPageRoute(builder: (context) => const EventFormScreen()),
    );
    _loadEvents();
  }

  Future<void> _openDetails(Event event) async {
    await Navigator.of(context, rootNavigator: true).push(
      MaterialPageRoute(builder: (context) => EventDetailScreen(event: event)),
    );
    _loadEvents();
  }

  Future<void> _unregister(Registration r) async {
    setState(() => _unregistering.add(r.eventId));
    final removed = await confirmAndUnregister(context, eventId: r.eventId, eventTitle: r.event.title);
    if (!mounted) return;
    setState(() {
      _unregistering.remove(r.eventId);
      if (removed) _registrations = _registrations.where((x) => x.id != r.id).toList();
    });
  }

  void _openOrganizerChat(Registration r) {
    openChat(
      context,
      eventId: r.eventId,
      eventTitle: r.event.title,
      otherUserId: r.organizerId,
      otherUserName: r.event.creatorName ?? 'Organizador',
    );
  }

  @override
  Widget build(BuildContext context) {
    final hasEvents = !_loading && _error == null && (_events.isNotEmpty || _registrations.isNotEmpty);

    final upcoming = _events.where((e) => !e.isFinished && !e.isSuspended).toList();
    final suspended = _events.where((e) => e.isSuspended).toList();
    final finished = _events.where((e) => e.isFinished).toList()..sort((a, b) => b.start.compareTo(a.start));

    return DefaultTabController(
      length: 4,
      child: Scaffold(
        appBar: AppBar(
          title: const Text(
            'Meus eventos',
            style: TextStyle(
              fontSize: 24,
              fontWeight: FontWeight.w600,
              color: AppColors.mainBlue,
            ),
          ),
          actions: [
            if (hasEvents)
              TextButton.icon(
                onPressed: _openCreateForm,
                icon: const Icon(Icons.add),
                label: const Text('Criar evento'),
              ),
          ],
          bottom: hasEvents
              ? TabBar(
            isScrollable: true,
            tabAlignment: TabAlignment.start,
            labelColor: AppColors.mainBlue,
            indicatorColor: AppColors.mainBlue,
            unselectedLabelColor: AppColors.textSecondary,
            tabs: [
              Tab(text: 'Próximos (${upcoming.length})'),
              Tab(text: 'Suspensos (${suspended.length})'),
              Tab(text: 'Finalizados (${finished.length})'),
              Tab(text: 'Inscrições (${_registrations.length})'),
            ],
          )
              : null,
        ),
        body: hasEvents
            ? TabBarView(
          children: [
            _buildEventList(upcoming, emptyMessage: 'Nenhum evento próximo.', showCreateButton: true),
            _buildEventList(suspended, emptyMessage: 'Nenhum evento suspenso.'),
            _buildEventList(finished, emptyMessage: 'Nenhum evento finalizado.'),
            _buildRegistrationList(),
          ],
        )
            : _buildBody(),
      ),
    );
  }

  Widget _buildBody() {
    if (_loading) {
      return const Center(child: CircularProgressIndicator());
    }

    if (_error != null) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(_error!, textAlign: TextAlign.center),
              const SizedBox(height: 16),
              OutlinedButton.icon(
                onPressed: _loadEvents,
                icon: const Icon(Icons.refresh),
                label: const Text('Tentar novamente'),
              ),
            ],
          ),
        ),
      );
    }

    return _EmptyState(
      message: 'Você ainda não criou nenhum evento',
      onCreate: _openCreateForm,
    );
  }

  Widget _buildEventList(List<Event> events, {required String emptyMessage, bool showCreateButton = false}) {
    if (events.isEmpty) {
      return RefreshIndicator(
        onRefresh: _loadEvents,
        child: ListView(
          children: [
            const SizedBox(height: 120),
            _EmptyState(message: emptyMessage, onCreate: showCreateButton ? _openCreateForm : null),
          ],
        ),
      );
    }

    return RefreshIndicator(
      onRefresh: _loadEvents,
      child: ListView(
        padding: EdgeInsets.fromLTRB(16, 8, 16, 8 + MediaQuery.paddingOf(context).bottom),
        children: [
          for (final event in events)
            _EventCard(event: event, onTap: () => _openDetails(event)),
        ],
      ),
    );
  }

  Widget _buildRegistrationList() {
    if (_registrations.isEmpty) {
      return RefreshIndicator(
        onRefresh: _loadEvents,
        child: ListView(
          children: [
            const SizedBox(height: 120),
            _EmptyState(
              message: 'Você ainda não se inscreveu em nenhum evento.',
              actionLabel: 'Explorar o feed',
              actionIcon: Icons.dynamic_feed_outlined,
              onCreate: () => RootShell.of(context).switchTab(_homeTabIndex),
            ),
          ],
        ),
      );
    }

    return RefreshIndicator(
      onRefresh: _loadEvents,
      child: ListView(
        padding: EdgeInsets.fromLTRB(16, 8, 16, 8 + MediaQuery.paddingOf(context).bottom),
        children: [
          for (final r in _registrations)
            _EventCard(
              event: r.event,
              footer: Row(
                children: [
                  TextButton.icon(
                    onPressed: () => _openOrganizerChat(r),
                    icon: const Icon(Icons.chat_bubble_outline, size: 18),
                    label: const Text('Organizador'),
                    style: TextButton.styleFrom(foregroundColor: AppColors.textSecondary),
                  ),
                  const Spacer(),
                  TextButton.icon(
                    onPressed: _unregistering.contains(r.eventId) ? null : () => _unregister(r),
                    icon: const Icon(Icons.event_busy, size: 18),
                    label: const Text('Remover inscrição'),
                    style: TextButton.styleFrom(foregroundColor: Colors.red.shade700),
                  ),
                ],
              ),
            ),
        ],
      ),
    );
  }
}

class _EmptyState extends StatelessWidget {
  final String message;
  final VoidCallback? onCreate;
  final String actionLabel;
  final IconData actionIcon;

  const _EmptyState({
    required this.message,
    this.onCreate,
    this.actionLabel = 'Criar evento',
    this.actionIcon = Icons.add,
  });

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            const Icon(Icons.event_note, size: 72, color: AppColors.textSecondary),
            const SizedBox(height: 16),
            Text(
              message,
              style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w600),
              textAlign: TextAlign.center,
            ),
            if (onCreate != null) ...[
              const SizedBox(height: 24),
              ElevatedButton.icon(
                onPressed: onCreate,
                icon: Icon(actionIcon),
                label: Text(actionLabel),
                style: ElevatedButton.styleFrom(
                  backgroundColor: AppColors.mainBlue,
                  foregroundColor: Colors.white,
                  padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 14),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _EventCard extends StatelessWidget {
  final Event event;
  final VoidCallback? onTap;

  /// Ações extras exibidas no rodapé do cartão (ex.: remover inscrição).
  final Widget? footer;

  const _EventCard({required this.event, this.onTap, this.footer});

  @override
  Widget build(BuildContext context) {
    return Opacity(
      opacity: event.isFinished ? 0.6 : 1,
      child: Card(
        margin: const EdgeInsets.symmetric(vertical: 6),
        color: AppColors.surface,
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(12),
          side: const BorderSide(color: AppColors.border),
        ),
        child: InkWell(
          borderRadius: BorderRadius.circular(12),
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Expanded(
                      child: Text(
                        event.title,
                        style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
                      ),
                    ),
                    EventBadges(event: event),
                  ],
                ),
                const SizedBox(height: 8),
                _InfoRow(icon: Icons.calendar_today, text: formatPeriod(event.start, event.end)),
                const SizedBox(height: 4),
                _InfoRow(
                  icon: Icons.place_outlined,
                  text: event.status == EventStatus.active ||
                                    event.status == EventStatus.canceled || event.status == EventStatus.pending
                      ? (event.venueName ?? 'Espaço alocado')
                      : 'Local a definir',
                ),
                if (event.description.isNotEmpty) ...[
                  const SizedBox(height: 8),
                  Text(
                    event.description,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(color: AppColors.textSecondary),
                  ),
                ],
                if (event.creatorName != null && footer != null) ...[
                  const SizedBox(height: 4),
                  _InfoRow(icon: Icons.person_outline, text: event.creatorName!),
                ],
                if (footer != null) ...[
                  const SizedBox(height: 4),
                  footer!,
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _InfoRow extends StatelessWidget {
  final IconData icon;
  final String text;

  const _InfoRow({required this.icon, required this.text});

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Icon(icon, size: 16, color: AppColors.textSecondary),
        const SizedBox(width: 6),
        Expanded(child: Text(text, style: const TextStyle(color: AppColors.textSecondary))),
      ],
    );
  }
}
