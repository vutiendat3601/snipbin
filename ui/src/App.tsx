import {
  Button,
  Dialog,
  DialogContent,
  DialogTitle,
  IconButton,
  List,
  ListItemButton,
  ListItemText,
  Snackbar,
  ThemeProvider,
  Tooltip,
  createTheme,
} from '@mui/material';
import { ArrowUpRight, Github, History, Moon, Sun, X } from 'lucide-react';
import { useMemo, useState } from 'react';
import { Link, useMatch } from 'react-router-dom';
import { pastePath, type Paste } from './api';
import { Create } from './Create';
import { Viewer } from './Viewer';

type Recent = Pick<Paste, 'key' | 'expiresAt'>;

function loadRecent(): Recent[] {
  try {
    const saved: Recent[] = JSON.parse(
      localStorage.getItem('snipbin.recent') || '[]',
    );
    return saved.filter(
      (item) =>
        typeof item.key === 'string' &&
        (!item.expiresAt || Date.parse(item.expiresAt) > Date.now()),
    );
  } catch {
    return [];
  }
}

function save(key: string, value: string) {
  try {
    localStorage.setItem(key, value);
  } catch {
    // Storage is optional. The current session still has the in-memory state.
  }
}

export function App() {
  const pasteKey = useMatch('/pastes/:key')?.params.key;
  const [recent, setRecent] = useState(loadRecent);
  const [historyOpen, setHistoryOpen] = useState(false);
  const [message, notify] = useState('');
  const [dark, setDark] = useState(() => {
    try {
      return localStorage.getItem('snipbin.theme') === 'dark';
    } catch {
      return false;
    }
  });

  const theme = useMemo(
    () =>
      createTheme({
        palette: {
          mode: dark ? 'dark' : 'light',
          primary: { main: dark ? '#b9adff' : '#6744e8' },
          background: { paper: dark ? '#292733' : '#ffffff' },
        },
        shape: { borderRadius: 10 },
        typography: {
          fontFamily: '"DM Sans Variable", sans-serif',
          button: { textTransform: 'none', fontWeight: 700 },
        },
      }),
    [dark],
  );

  function updateRecent(items: Recent[]) {
    setRecent(items);
    save('snipbin.recent', JSON.stringify(items));
  }

  function remember({ key, expiresAt }: Paste) {
    updateRecent(
      [{ key, expiresAt }, ...recent.filter((item) => item.key !== key)].slice(
        0,
        20,
      ),
    );
  }

  const modeLabel = `Switch to ${dark ? 'light' : 'dark'} mode`;
  return (
    <ThemeProvider theme={theme}>
      <div className={`app ${dark ? 'dark' : ''}`}>
        <header>
          <nav>
            <Link to="/" className="brand" aria-label="Snipbin home">
              <img alt="" src="/favicon.svg" width="42" height="42" />
              Snipbin
            </Link>
            <Button
              className="text-action recent-button"
              startIcon={<History />}
              onClick={() => setHistoryOpen(true)}
            >
              Recent pastes
            </Button>
            <span className="separator" />
            <Tooltip title={modeLabel}>
              <IconButton
                aria-label={modeLabel}
                onClick={() => {
                  save('snipbin.theme', dark ? 'light' : 'dark');
                  setDark(!dark);
                }}
              >
                {dark ? <Sun size={21} /> : <Moon size={21} />}
              </IconButton>
            </Tooltip>
            <Tooltip title="Snipbin on GitHub">
              <IconButton
                className="github"
                href="https://github.com/vutiendat3601/snipbin"
                target="_blank"
                rel="noopener noreferrer"
                aria-label="Snipbin on GitHub"
              >
                <Github size={21} />
              </IconButton>
            </Tooltip>
          </nav>
        </header>
        <main>
          {pasteKey ? (
            <Viewer
              key={pasteKey}
              pasteKey={pasteKey}
              notify={notify}
              createdHere={recent.some((item) => item.key === pasteKey)}
              forget={(key) =>
                updateRecent(recent.filter((item) => item.key !== key))
              }
            />
          ) : (
            <Create remember={remember} notify={notify} />
          )}
        </main>
        <Dialog
          open={historyOpen}
          onClose={() => setHistoryOpen(false)}
          fullWidth
          maxWidth="xs"
          aria-labelledby="recent-title"
        >
          <DialogTitle id="recent-title" className="dialog-title">
            Recent pastes
            <IconButton
              aria-label="Close"
              onClick={() => setHistoryOpen(false)}
            >
              <X size={21} />
            </IconButton>
          </DialogTitle>
          <DialogContent>
            {recent.length === 0 ? (
              'Pastes you create in this browser will appear here.'
            ) : (
              <List disablePadding>
                {recent.map(({ key, expiresAt }) => (
                  <ListItemButton
                    key={key}
                    component={Link}
                    to={pastePath(key)}
                    target="_blank"
                    rel="noopener noreferrer"
                    onClick={() => setHistoryOpen(false)}
                  >
                    <ListItemText
                      primary={key}
                      secondary={
                        expiresAt
                          ? `Expires ${new Date(expiresAt).toLocaleString()}`
                          : 'No expiration'
                      }
                    />
                    <ArrowUpRight size={18} />
                  </ListItemButton>
                ))}
              </List>
            )}
          </DialogContent>
        </Dialog>
        <Snackbar
          open={Boolean(message)}
          autoHideDuration={3500}
          onClose={() => notify('')}
          message={message}
          anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
        />
      </div>
    </ThemeProvider>
  );
}
