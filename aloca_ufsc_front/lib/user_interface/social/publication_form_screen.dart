import 'package:flutter/material.dart';

import '../../main.dart';
import '../../models/event_model.dart';
import '../../models/publication_model.dart';
import '../../theme.dart';
import '../../widgets.dart';
import 'social_actions.dart';

/// Criação de uma publicação atrelada a um evento do próprio usuário (US 1).
class PublicationFormScreen extends StatefulWidget {
  const PublicationFormScreen({super.key});

  @override
  State<PublicationFormScreen> createState() => _PublicationFormScreenState();
}

class _PublicationFormScreenState extends State<PublicationFormScreen> {
  static const _maxTitle = 100;
  static const _maxDescription = 2000;

  final _formKey = GlobalKey<FormState>();
  final _title = TextEditingController();
  final _description = TextEditingController();
  final _photoUrl = TextEditingController();

  List<Event> _events = [];
  Event? _selected;
  bool _loading = true;
  bool _saving = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _photoUrl.addListener(() => setState(() {}));
    _loadEvents();
  }

  @override
  void dispose() {
    _title.dispose();
    _description.dispose();
    _photoUrl.dispose();
    super.dispose();
  }

  Future<void> _loadEvents() async {
    try {
      final result = await appState.fetchPublishableEvents();
      if (!mounted) return;
      setState(() {
        if (result.isError) {
          _error = 'Não foi possível carregar seus eventos.';
        } else {
          _events = result.data ?? [];
          if (_events.isNotEmpty) _select(_events.first);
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

  /// Sugere título e descrição a partir do evento, sem sobrescrever o que o usuário já digitou.
  void _select(Event? event) {
    final previous = _selected;
    _selected = event;
    if (event == null) return;
    if (_title.text.isEmpty || _title.text == previous?.title) _title.text = event.title;
    if (_description.text.isEmpty || _description.text == previous?.description) {
      _description.text = event.description;
    }
  }

  bool get _hasValidPhoto {
    final url = _photoUrl.text.trim();
    return url.startsWith('http://') || url.startsWith('https://');
  }

  Future<void> _submit() async {
    if (_selected == null || !_formKey.currentState!.validate()) return;

    setState(() => _saving = true);
    try {
      final result = await appState.createPublication(PublicationRequest(
        eventId: _selected!.id!,
        title: _title.text.trim(),
        description: _description.text.trim(),
        photoUrl: _photoUrl.text.trim().isEmpty ? null : _photoUrl.text.trim(),
      ));
      if (!mounted) return;
      if (result.isError) {
        showToast(context, 'Sua sessão expirou. Entre novamente.');
        return;
      }
      showToast(context, 'Publicação criada!');
      Navigator.of(context).pop(result.data);
    } catch (e) {
      if (mounted) showToast(context, errorMessage(e));
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Nova publicação')),
      body: _buildBody(),
    );
  }

  Widget _buildBody() {
    if (_loading) return const Center(child: CircularProgressIndicator());

    if (_error != null) {
      return Center(child: Padding(padding: const EdgeInsets.all(24), child: Text(_error!, textAlign: TextAlign.center)));
    }

    if (_events.isEmpty) {
      return const Center(
        child: Padding(
          padding: EdgeInsets.all(32),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(Icons.campaign_outlined, size: 64, color: AppColors.textSecondary),
              SizedBox(height: 16),
              Text(
                'Nenhum evento disponível para publicar',
                textAlign: TextAlign.center,
                style: TextStyle(fontSize: 18, fontWeight: FontWeight.w600),
              ),
              SizedBox(height: 8),
              Text(
                'Só aparecem aqui os seus eventos ativos (com espaço aprovado), que ainda não '
                'terminaram e que ainda não foram publicados.',
                textAlign: TextAlign.center,
                style: TextStyle(color: AppColors.textSecondary),
              ),
            ],
          ),
        ),
      );
    }

    return Form(
      key: _formKey,
      child: ListView(
        padding: const EdgeInsets.all(24),
        children: [
          DropdownButtonFormField<Event>(
            initialValue: _selected,
            isExpanded: true,
            decoration: InputDecoration(
              labelText: 'Evento',
              filled: true,
              fillColor: AppColors.secondaryBlue,
              border: OutlineInputBorder(borderRadius: BorderRadius.circular(12), borderSide: BorderSide.none),
            ),
            items: [
              for (final e in _events)
                DropdownMenuItem(value: e, child: Text(e.title, overflow: TextOverflow.ellipsis)),
            ],
            onChanged: (e) => setState(() => _select(e)),
          ),
          if (_selected != null)
            Padding(
              padding: const EdgeInsets.fromLTRB(4, 8, 4, 0),
              child: Text(
                '${formatPeriod(_selected!.start, _selected!.end)}'
                '${_selected!.venueName != null ? ' · ${_selected!.venueName}' : ''}',
                style: const TextStyle(color: AppColors.textSecondary),
              ),
            ),
          const SizedBox(height: 20),
          textField(
            controller: _title,
            label: 'Título da publicação',
            maxLength: _maxTitle,
            validator: (v) => (v == null || v.trim().isEmpty) ? 'Informe um título.' : null,
          ),
          const SizedBox(height: 12),
          textField(
            controller: _description,
            label: 'Descrição',
            maxLines: 5,
            maxLength: _maxDescription,
            validator: (_) => null,
          ),
          const SizedBox(height: 12),
          textField(
            controller: _photoUrl,
            label: 'Link da foto (opcional)',
            keyboard: TextInputType.url,
            validator: (v) {
              final url = v?.trim() ?? '';
              if (url.isEmpty || _hasValidPhoto) return null;
              return 'O link deve começar com http:// ou https://';
            },
          ),
          if (_hasValidPhoto) ...[
            const SizedBox(height: 12),
            ClipRRect(
              borderRadius: BorderRadius.circular(12),
              child: AspectRatio(
                aspectRatio: 16 / 9,
                child: Image.network(
                  _photoUrl.text.trim(),
                  fit: BoxFit.cover,
                  errorBuilder: (context, error, stackTrace) => Container(
                    color: AppColors.surfaceAlt,
                    alignment: Alignment.center,
                    child: const Text('Não foi possível carregar a imagem.',
                        style: TextStyle(color: AppColors.textSecondary)),
                  ),
                ),
              ),
            ),
          ],
          const SizedBox(height: 28),
          ElevatedButton.icon(
            onPressed: _saving ? null : _submit,
            icon: _saving
                ? const SizedBox(width: 18, height: 18, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white))
                : const Icon(Icons.campaign_outlined),
            label: const Text('Publicar'),
            style: ElevatedButton.styleFrom(
              backgroundColor: AppColors.mainBlue,
              foregroundColor: Colors.white,
              padding: const EdgeInsets.symmetric(vertical: 16),
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
            ),
          ),
        ],
      ),
    );
  }
}
