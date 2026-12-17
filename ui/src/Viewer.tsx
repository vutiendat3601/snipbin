import {
  Alert,
  Button,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  InputBase,
} from '@mui/material';
import { Copy, ExternalLink, Link2, Plus, Trash2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  deletePaste,
  errorMessage,
  pastePath,
  rawPath,
  readPaste,
  type Paste,
} from './api';
import { Editor } from './Editor';
import { Heading } from './Heading';

type ViewerProps = {
  pasteKey: string;
  createdHere: boolean;
  forget: (key: string) => void;
  notify: (message: string) => void;
};

export function Viewer({ pasteKey, createdHere, forget, notify }: ViewerProps) {
  const navigate = useNavigate();
  const [paste, setPaste] = useState<Paste & { body: string }>();
  const [error, setError] = useState('');
  const [confirm, setConfirm] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const link = location.origin + pastePath(pasteKey);

  useEffect(() => {
    const controller = new AbortController();
    readPaste(pasteKey, controller.signal)
      .then(setPaste)
      .catch((err) => {
        if (!controller.signal.aborted) setError(errorMessage(err));
      });
    return () => controller.abort();
  }, [pasteKey]);

  async function copy(text: string) {
    try {
      await navigator.clipboard.writeText(text);
      notify('Copied to clipboard.');
    } catch {
      notify('Clipboard unavailable. Select and copy the text manually.');
    }
  }

  async function remove() {
    setDeleting(true);
    try {
      await deletePaste(pasteKey);
      forget(pasteKey);
      navigate('/', { replace: true });
      notify('Paste deleted.');
    } catch (err) {
      notify(errorMessage(err));
      setConfirm(false);
      setDeleting(false);
    }
  }

  const newPaste = (
    <Button component={Link} to="/" startIcon={<Plus />}>
      New paste
    </Button>
  );
  if (error) {
    return (
      <>
        <Heading title="Paste unavailable" subtitle={error} />
        <div className="viewer-actions">
          {newPaste}
          <Button onClick={() => location.reload()}>Try again</Button>
        </div>
      </>
    );
  }
  if (!paste)
    return (
      <div className="loading">
        <CircularProgress aria-label="Loading paste" />
      </div>
    );
  return (
    <>
      <Heading
        title="Shared paste"
        subtitle={
          paste.expiresAt
            ? `Expires ${new Date(paste.expiresAt).toLocaleString()}`
            : 'No expiration'
        }
      />
      <div className="share-row">
        <InputBase
          className="field-input"
          readOnly
          value={link}
          inputProps={{
            'aria-label': 'Share link',
            onFocus: (event) => event.target.select(),
          }}
          startAdornment={<Link2 size={20} />}
        />
        <Button
          className="primary-action"
          variant="contained"
          onClick={() => copy(link)}
          endIcon={<Copy />}
        >
          Copy link
        </Button>
      </div>
      <Editor
        value={paste.body}
        onCopy={() => copy(paste.body)}
        notify={notify}
      />
      <div className="viewer-actions">
        {newPaste}
        <Button
          href={rawPath(pasteKey)}
          target="_blank"
          rel="noopener noreferrer"
          startIcon={<ExternalLink />}
        >
          Raw
        </Button>
        {createdHere && (
          <Button
            color="error"
            onClick={() => setConfirm(true)}
            startIcon={<Trash2 />}
          >
            Delete
          </Button>
        )}
      </div>
      <Dialog
        open={confirm}
        onClose={() => !deleting && setConfirm(false)}
        aria-labelledby="delete-title"
      >
        <DialogTitle id="delete-title">Delete paste?</DialogTitle>
        <DialogContent>
          <Alert severity="warning">
            This will remove the paste for everyone. This can’t be undone.
          </Alert>
        </DialogContent>
        <DialogActions>
          <Button disabled={deleting} onClick={() => setConfirm(false)}>
            Cancel
          </Button>
          <Button
            color="error"
            variant="contained"
            loading={deleting}
            onClick={remove}
          >
            Delete paste
          </Button>
        </DialogActions>
      </Dialog>
    </>
  );
}
