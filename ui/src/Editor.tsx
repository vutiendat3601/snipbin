import { defaultKeymap, history, historyKeymap } from '@codemirror/commands';
import { Compartment, EditorState } from '@codemirror/state';
import { EditorView, keymap, lineNumbers, placeholder } from '@codemirror/view';
import { Button, IconButton, Tooltip } from '@mui/material';
import {
  CodeXml,
  Copy,
  Maximize2,
  Minimize2,
  Upload,
  WrapText,
} from 'lucide-react';
import { useEffect, useRef, useState } from 'react';

type EditorProps = {
  value: string;
  onChange?: (text: string) => void;
  onCopy?: () => void;
  notify: (message: string) => void;
};

const shortcut = /Mac|iPhone|iPad/.test(navigator.platform) ? '⌘' : 'Ctrl';
const wrapping = new Compartment();

function sizeLabel(text: string) {
  const bytes = new Blob([text]).size;
  if (bytes >= 1048576) return `${(bytes / 1048576).toFixed(1)} MB`;
  if (bytes >= 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${bytes} ${bytes === 1 ? 'byte' : 'bytes'}`;
}

export function Editor({ value, onChange, onCopy, notify }: EditorProps) {
  const host = useRef<HTMLDivElement>(null);
  const file = useRef<HTMLInputElement>(null);
  const view = useRef<EditorView | null>(null);
  const initial = useRef(value);
  const [wrap, setWrap] = useState(false);
  const [expanded, setExpanded] = useState(false);

  useEffect(() => {
    const editor = new EditorView({
      parent: host.current!,
      doc: initial.current,
      extensions: [
        lineNumbers(),
        wrapping.of([]),
        EditorView.contentAttributes.of({
          'aria-label': 'Paste content',
          'aria-multiline': 'true',
          spellcheck: 'false',
          autocapitalize: 'off',
        }),
        onChange
          ? [
              history(),
              keymap.of([...defaultKeymap, ...historyKeymap]),
              placeholder('Paste or type your content here...'),
              EditorView.updateListener.of((update) => {
                if (update.docChanged) onChange(update.state.doc.toString());
              }),
            ]
          : [EditorState.readOnly.of(true), EditorView.editable.of(false)],
      ],
    });
    view.current = editor;
    return () => {
      view.current = null;
      editor.destroy();
    };
  }, [onChange]);

  useEffect(() => {
    view.current?.dispatch({
      effects: wrapping.reconfigure(wrap ? EditorView.lineWrapping : []),
    });
  }, [wrap]);

  useEffect(() => {
    if (!expanded) return;
    function close(event: KeyboardEvent) {
      if (event.key === 'Escape') setExpanded(false);
    }
    document.addEventListener('keydown', close);
    return () => document.removeEventListener('keydown', close);
  }, [expanded]);

  async function insertFile(upload: File) {
    try {
      const text = await upload.text();
      if (text.includes('\0')) throw new Error();
      const editor = view.current;
      if (!editor) return;
      editor.dispatch(editor.state.replaceSelection(text), {
        scrollIntoView: true,
      });
      editor.focus();
    } catch {
      notify('Unable to import this file. Choose a plain text file.');
    }
  }

  const expandLabel = expanded ? 'Exit full screen' : 'Full screen';
  return (
    <section
      className={`editor ${expanded ? 'expanded' : ''}`}
      aria-label="Text editor"
    >
      <div className="toolbar">
        <strong>
          <CodeXml size={23} strokeWidth={2.4} />
          Content
        </strong>
        {onChange ? (
          <>
            <input
              type="file"
              hidden
              ref={file}
              onChange={(event) => {
                const upload = event.target.files?.[0];
                if (upload) void insertFile(upload);
                event.target.value = '';
              }}
            />
            <Button
              className="text-action"
              onClick={() => file.current?.click()}
              startIcon={<Upload />}
            >
              Upload file
            </Button>
          </>
        ) : (
          <Button className="text-action" onClick={onCopy} startIcon={<Copy />}>
            Copy text
          </Button>
        )}
        <span className="separator" />
        <Tooltip title="Wrap lines">
          <IconButton
            aria-label="Wrap lines"
            aria-pressed={wrap}
            onClick={() => setWrap(!wrap)}
          >
            <WrapText size={20} />
          </IconButton>
        </Tooltip>
        <Tooltip title={expandLabel}>
          <IconButton
            aria-label={expandLabel}
            onClick={() => setExpanded(!expanded)}
          >
            {expanded ? <Minimize2 size={19} /> : <Maximize2 size={19} />}
          </IconButton>
        </Tooltip>
      </div>
      <div className="code" ref={host} />
      <div className="status">
        <span>
          {value.length.toLocaleString()}{' '}
          {value.length === 1 ? 'character' : 'characters'}
        </span>
        <span className="dot" />
        <span>{sizeLabel(value)}</span>
        {onChange &&
          (expanded ? (
            <Button type="submit">Create paste</Button>
          ) : (
            <span className="shortcut">
              <kbd>{shortcut}</kbd> + <kbd>Enter</kbd> to create
            </span>
          ))}
      </div>
    </section>
  );
}
