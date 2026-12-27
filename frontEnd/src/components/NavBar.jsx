import { AppBar, Box, Button, Toolbar, Typography } from '@mui/material';
import AssessmentOutlinedIcon from '@mui/icons-material/AssessmentOutlined';
import AutoAwesomeOutlinedIcon from '@mui/icons-material/AutoAwesomeOutlined';
import CloudUploadOutlinedIcon from '@mui/icons-material/CloudUploadOutlined';
import CompareArrowsOutlinedIcon from '@mui/icons-material/CompareArrowsOutlined';
import MonitorHeartOutlinedIcon from '@mui/icons-material/MonitorHeartOutlined';
import { Link, NavLink } from 'react-router-dom';

const links = [
  { label: 'Compare', path: '/compare', icon: <CompareArrowsOutlinedIcon /> },
  { label: 'Reports', path: '/reports', icon: <AssessmentOutlinedIcon /> },
  { label: 'Upload', path: '/upload', icon: <CloudUploadOutlinedIcon /> },
  { label: 'Agent', path: '/chat', icon: <AutoAwesomeOutlinedIcon /> },
];

function NavBar() {
  return (
    <AppBar
      position="static"
      elevation={0}
      sx={{
        background: 'linear-gradient(90deg, #0f172a 0%, #1e293b 100%)',
        borderBottom: '1px solid rgba(255, 255, 255, 0.08)',
      }}
    >
      <Toolbar sx={{ flexDirection: { xs: 'column', md: 'row' }, gap: 1, py: { xs: 1, md: 0 } }}>
        <Box sx={{ flexGrow: 1, display: 'flex', alignItems: 'center', width: { xs: '100%', md: 'auto' } }}>
          <Typography
            variant="h6"
            component={Link}
            to="/"
            sx={{
              color: '#f8fafc',
              textDecoration: 'none',
              display: 'inline-flex',
              alignItems: 'center',
              gap: 1,
              fontWeight: 600,
              letterSpacing: '0.01em',
            }}
          >
            <MonitorHeartOutlinedIcon sx={{ color: '#38bdf8' }} />
            TrafficWatch
          </Typography>
        </Box>
        <Box
          component="nav"
          sx={{
            display: 'grid',
            gridTemplateColumns: { xs: 'repeat(4, 1fr)', md: 'repeat(4, auto)' },
            gap: { xs: 0.5, md: 1 },
            width: { xs: '100%', md: 'auto' },
          }}
        >
          {links.map((link) => (
            <Button
              key={link.path}
              color="inherit"
              startIcon={link.icon}
              component={NavLink}
              to={link.path}
              sx={{
                color: '#e2e8f0',
                borderRadius: 2,
                px: { xs: 0.5, md: 1.5 },
                minWidth: 0,
                minHeight: { xs: 56, md: 40 },
                flexDirection: { xs: 'column', md: 'row' },
                '& .MuiButton-startIcon': { ml: 0, mr: { xs: 0, md: 1 } },
                '&:hover': { bgcolor: 'rgba(255, 255, 255, 0.08)' },
                '&.active': { color: '#ffffff', bgcolor: 'rgba(255, 255, 255, 0.14)' },
              }}
            >
              {link.label}
            </Button>
          ))}
        </Box>
      </Toolbar>
    </AppBar>
  );
}

export default NavBar;
