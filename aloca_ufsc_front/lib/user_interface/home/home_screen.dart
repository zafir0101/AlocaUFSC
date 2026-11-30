import 'dart:async';

import 'package:flutter/material.dart';
import '../auth/auth_screen.dart';
import '../../theme.dart';
import '../notification/notification_bell.dart';
import '../social/chat_button.dart';
import '../social/publication_card.dart';
import '../social/publication_form_screen.dart';
import '../social/social_actions.dart';
import '../../models/publication_model.dart';
import '../../main.dart';

/// Tela inicial: feed da rede social com busca de eventos.
class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final _search = TextEditingController();
  Timer? _debounce;

  List<Publication> _feed = [];
  bool _loading = true;
  String? _error;

  /// Eventos com inscrição/cancelamento em andamento (desabilita o botão).
  final Set<String> _busy = {};

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _debounce?.cancel();
    _search.dispose();
    super.dispose();
  }

  void _logout(BuildContext context) {
    appState.logout();

    Navigator.of(context).pushAndRemoveUntil(
      MaterialPageRoute(builder: (context) => const AuthScreen()),
      (route) => false,
    );
  }

  Future<void> _load() async {
    final query = _search.text;
    setState(() {
      _loading = _feed.isEmpty;
      _error = null;
    });
    try {
      final result = await appState.fetchFeed(query: query);
      // Ignora respostas de buscas que já foram substituídas por outra.
      if (!mounted || query != _search.text) return;
      setState(() {
        if (result.isError) {
          _error = 'Não foi possível carregar o feed.';
        } else {
          _feed = result.data ?? [];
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

  void _onSearchChanged(String _) {
    setState(() {}); // atualiza o botão de limpar
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 400), _load);
  }

  void _clearSearch() {
    _search.clear();
    _onSearchChanged('');
  }

  Future<void> _toggleRegistration(Publication p) async {
    setState(() => _busy.add(p.eventId));
    final changed = p.registered
        ? await confirmAndUnregister(context, eventId: p.eventId, eventTitle: p.eventTitle)
        : await registerWithFeedback(context, p.eventId);
    if (!mounted) return;
    setState(() {
      _busy.remove(p.eventId);
      if (changed) {
        _feed = [
          for (final item in _feed)
            item.id == p.id
                ? item.copyWith(
                    registered: !p.registered,
                    registrationCount: p.registrationCount + (p.registered ? -1 : 1),
                  )
                : item,
        ];
      }
    });
  }

  Future<void> _openChat(Publication p) {
    return openChat(
      context,
      eventId: p.eventId,
      eventTitle: p.eventTitle,
      otherUserId: p.organizerId,
      otherUserName: p.organizerName,
    );
  }

  Future<void> _openCreateForm() async {
    final created = await Navigator.of(context, rootNavigator: true).push<Publication>(
      MaterialPageRoute(builder: (_) => const PublicationFormScreen()),
    );
    if (created != null) _load();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Row(
              children: [
                const Padding(
                  padding: EdgeInsets.only(right: 10),
                  child: Icon(Icons.school_outlined, size: 36, color: AppColors.mainBlue),
                ),
                const Text(
                  'AlocaUFSC',
                  style: TextStyle(
                    fontSize: 24,
                    fontWeight: FontWeight.w600,
                    color: AppColors.mainBlue,
                  ),
                ),
              ]
            ),
            Row(
              children: [
                const ChatButton(),
                const NotificationBell(),
                IconButton(
                  onPressed: () => _logout(context),
                  icon: const Icon(Icons.settings, size: 24, color: AppColors.mainBlue),
                  alignment: Alignment.topRight,
                ),
              ],
            ),
          ]
        ),
      ),
      body: Column(
        children: [
          _buildSearchBar(),
          Expanded(child: _buildFeed()),
        ],
      ),
    );
  }

  Widget _buildSearchBar() {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 8),
      child: Row(
        children: [
          Expanded(
            child: TextField(
              controller: _search,
              onChanged: _onSearchChanged,
              textInputAction: TextInputAction.search,
              decoration: InputDecoration(
                hintText: 'Pesquisar eventos',
                prefixIcon: const Icon(Icons.search, color: AppColors.textSecondary),
                suffixIcon: _search.text.isEmpty
                    ? null
                    : IconButton(onPressed: _clearSearch, icon: const Icon(Icons.close), tooltip: 'Limpar busca'),
                filled: true,
                fillColor: AppColors.secondaryBlue,
                isDense: true,
                contentPadding: const EdgeInsets.symmetric(vertical: 12),
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(14), borderSide: BorderSide.none),
              ),
            ),
          ),
          const SizedBox(width: 8),
          IconButton.filled(
            onPressed: _openCreateForm,
            tooltip: 'Nova publicação',
            style: IconButton.styleFrom(
              backgroundColor: AppColors.mainBlue,
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
              fixedSize: const Size(46, 46),
            ),
            icon: const Icon(Icons.add, color: Colors.white),
          ),
        ],
      ),
    );
  }

  Widget _buildFeed() {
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

    final bottomPadding = 8 + MediaQuery.paddingOf(context).bottom;

    if (_feed.isEmpty) {
      final searching = _search.text.trim().isNotEmpty;
      return RefreshIndicator(
        onRefresh: _load,
        child: ListView(
          padding: EdgeInsets.fromLTRB(32, 96, 32, bottomPadding),
          children: [
            Icon(searching ? Icons.search_off : Icons.dynamic_feed_outlined, size: 72, color: AppColors.textSecondary),
            const SizedBox(height: 16),
            Text(
              searching ? 'Nenhum evento encontrado para "${_search.text.trim()}"' : 'Nenhuma publicação por aqui ainda',
              textAlign: TextAlign.center,
              style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w600),
            ),
            const SizedBox(height: 8),
            Text(
              searching
                  ? 'Tente buscar pelo nome do evento, local ou organizador.'
                  : 'Publique um evento seu com o botão + para divulgá-lo à comunidade.',
              textAlign: TextAlign.center,
              style: const TextStyle(color: AppColors.textSecondary),
            ),
          ],
        ),
      );
    }

    return RefreshIndicator(
      onRefresh: _load,
      child: ListView.builder(
        padding: EdgeInsets.fromLTRB(16, 0, 16, bottomPadding),
        itemCount: _feed.length,
        itemBuilder: (_, i) {
          final p = _feed[i];
          return PublicationCard(
            publication: p,
            busy: _busy.contains(p.eventId),
            onToggleRegistration: () => _toggleRegistration(p),
            onOpenChat: () => _openChat(p),
          );
        },
      ),
    );
  }
}
