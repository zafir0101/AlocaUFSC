import 'package:flutter/material.dart';

import '../../models/event_model.dart';
import '../../models/publication_model.dart';
import '../../theme.dart';

class PublicationCard extends StatelessWidget {
  final Publication publication;
  final bool busy;
  final VoidCallback onToggleRegistration;
  final VoidCallback onOpenChat;

  const PublicationCard({
    super.key,
    required this.publication,
    required this.busy,
    required this.onToggleRegistration,
    required this.onOpenChat,
  });

  @override
  Widget build(BuildContext context) {
    final p = publication;
    return Card(
      margin: const EdgeInsets.symmetric(vertical: 6),
      color: AppColors.surface,
      elevation: 0,
      clipBehavior: Clip.antiAlias,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: const BorderSide(color: AppColors.border),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          if (p.photoUrl != null && p.photoUrl!.isNotEmpty) _Photo(url: p.photoUrl!),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 14, 16, 8),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(p.title, style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w700)),
                const SizedBox(height: 2),
                Text(
                  p.eventTitle,
                  style: const TextStyle(fontSize: 13, fontWeight: FontWeight.w600, color: AppColors.mainBlue),
                ),
                const SizedBox(height: 10),
                _InfoRow(icon: Icons.calendar_today, text: formatPeriod(p.start, p.end)),
                const SizedBox(height: 4),
                _InfoRow(icon: Icons.place_outlined, text: p.venueName ?? 'Local a definir'),
                const SizedBox(height: 4),
                _InfoRow(icon: Icons.person_outline, text: p.organizerName),
                if (p.description.isNotEmpty) ...[
                  const SizedBox(height: 10),
                  Text(p.description, style: const TextStyle(fontSize: 14.5, height: 1.35)),
                ],
              ],
            ),
          ),
          const Divider(height: 1, color: AppColors.border),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 4, 8, 4),
            child: Row(
              children: [
                const Icon(Icons.group_outlined, size: 18, color: AppColors.textSecondary),
                const SizedBox(width: 6),
                Text(
                  p.registrationCount == 1 ? '1 inscrito' : '${p.registrationCount} inscritos',
                  style: const TextStyle(color: AppColors.textSecondary),
                ),
                const Spacer(),
                if (p.mine)
                  const Padding(
                    padding: EdgeInsets.symmetric(horizontal: 8, vertical: 12),
                    child: Text(
                      'Seu evento',
                      style: TextStyle(color: AppColors.mainBlue, fontWeight: FontWeight.w600),
                    ),
                  )
                else ...[
                  IconButton(
                    onPressed: onOpenChat,
                    tooltip: 'Conversar com o organizador',
                    visualDensity: VisualDensity.compact,
                    icon: const Icon(Icons.chat_bubble_outline, size: 20, color: AppColors.textSecondary),
                  ),
                  const SizedBox(width: 4),
                  _RegistrationButton(registered: p.registered, busy: busy, onPressed: onToggleRegistration),
                ],
              ],
            ),
          ),
        ],
      ),
    );
  }
}

/// Mesmo lugar para inscrever e cancelar: o botão troca de acordo com a situação.
class _RegistrationButton extends StatelessWidget {
  final bool registered;
  final bool busy;
  final VoidCallback onPressed;

  const _RegistrationButton({required this.registered, required this.busy, required this.onPressed});

  @override
  Widget build(BuildContext context) {
    final spinner = SizedBox(
      width: 16,
      height: 16,
      child: CircularProgressIndicator(strokeWidth: 2, color: registered ? Colors.red.shade700 : Colors.white),
    );

    if (registered) {
      return OutlinedButton.icon(
        onPressed: busy ? null : onPressed,
        icon: busy ? spinner : const Icon(Icons.event_busy, size: 18),
        label: const Text('Cancelar inscrição'),
        style: OutlinedButton.styleFrom(
          foregroundColor: Colors.red.shade700,
          side: BorderSide(color: Colors.red.shade200),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
        ),
      );
    }
    return ElevatedButton.icon(
      onPressed: busy ? null : onPressed,
      icon: busy ? spinner : const Icon(Icons.event_available, size: 18),
      label: const Text('Inscrever-se'),
      style: ElevatedButton.styleFrom(
        backgroundColor: AppColors.mainBlue,
        foregroundColor: Colors.white,
        elevation: 0,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
      ),
    );
  }
}

class _Photo extends StatelessWidget {
  final String url;

  const _Photo({required this.url});

  @override
  Widget build(BuildContext context) {
    return AspectRatio(
      aspectRatio: 16 / 9,
      child: Image.network(
        url,
        fit: BoxFit.cover,
        loadingBuilder: (context, child, progress) =>
            progress == null ? child : Container(color: AppColors.surfaceAlt),
        errorBuilder: (context, error, stackTrace) => Container(
          color: AppColors.surfaceAlt,
          alignment: Alignment.center,
          child: const Icon(Icons.image_not_supported_outlined, color: AppColors.textSecondary),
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
