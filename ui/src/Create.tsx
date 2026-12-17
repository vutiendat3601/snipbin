import { Alert, Button, InputBase, MenuItem, Select } from '@mui/material';
import { ArrowRight, ChevronDown, Clock3, Globe2, Link2 } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { createPaste, errorMessage, pastePath, type Paste } from './api';
import { Editor } from './Editor';
import { Heading } from './Heading';

const expirations = [
  [1800, '30 minutes'],
  [3600, '1 hour'],
  [86400, '1 day'],
  [604800, '1 week'],
  [2592000, '30 days'],
  [31536000, 'Maximum (1 year)'],
] as const;

type CreateProps = {
  remember: (paste: Paste) => void;
  notify: (message: string) => void;
};

export function Create({ remember, notify }: CreateProps) {
  const navigate = useNavigate();
  const [body, setBody] = useState('');
  const [alias, setAlias] = useState('');
  const [ttl, setTtl] = useState(86400);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (saving) return;
    if (!body.trim())
      return setError('Add some content before creating your paste.');
    if (alias && !/^[\w-]{8,32}$/.test(alias)) {
      return setError(
        'Use 8–32 letters, numbers, underscores, or hyphens for the alias.',
      );
    }
    setSaving(true);
    setError('');
    try {
      const paste = await createPaste({
        body,
        ttlSeconds: ttl,
        alias: alias || undefined,
      });
      remember(paste);
      navigate(pastePath(paste.key));
      notify('Paste created. Your link is ready to share.');
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <Heading
        title="New paste"
        subtitle="Share code, logs, or plain text with a simple link."
      />
      <form
        onSubmit={submit}
        onKeyDownCapture={(event) => {
          if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) {
            event.preventDefault();
            event.stopPropagation();
            event.currentTarget.requestSubmit();
          }
        }}
      >
        <div inert={saving}>
          <Editor value={body} onChange={setBody} notify={notify} />
        </div>
        <div className="controls">
          <div className="field">
            <label id="expiration-label" htmlFor="expiration">
              Expiration
            </label>
            <Select
              id="expiration"
              labelId="expiration-label"
              className="field-input"
              variant="standard"
              disableUnderline
              disabled={saving}
              value={ttl}
              startAdornment={<Clock3 size={20} />}
              IconComponent={ChevronDown}
              onChange={(event) => setTtl(Number(event.target.value))}
            >
              {expirations.map(([seconds, label]) => (
                <MenuItem key={seconds} value={seconds}>
                  {label}
                </MenuItem>
              ))}
            </Select>
          </div>
          <div className="field">
            <label htmlFor="alias">
              Custom alias <span>(optional)</span>
            </label>
            <InputBase
              id="alias"
              className="field-input"
              placeholder="my-custom-link"
              startAdornment={<Link2 size={21} />}
              value={alias}
              disabled={saving}
              onChange={(event) => setAlias(event.target.value)}
              inputProps={{
                maxLength: 32,
                autoComplete: 'off',
                spellCheck: false,
              }}
            />
          </div>
          <Button
            className="primary-action"
            variant="contained"
            type="submit"
            loading={saving}
            endIcon={<ArrowRight strokeWidth={2.5} />}
          >
            Create paste
          </Button>
        </div>
        {error && (
          <Alert severity="error" onClose={() => setError('')}>
            {error}
          </Alert>
        )}
        <p className="notice">
          <Globe2 size={16} />
          Anyone with the link can view this paste.
        </p>
      </form>
    </>
  );
}
