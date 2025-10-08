import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import Card from '../components/Card';
import Button from '../components/Button';
import LoadingSpinner from '../components/LoadingSpinner';
import { formatDateTime } from '../utils';
import { 
  Code, 
  Users, 
  FolderOpen, 
  Clock, 
  Star,
  Plus,
  Search,
  Settings,
  LogOut
} from 'lucide-react';

const Dashboard = () => {
  const { user, logout } = useAuth();
  const [recentProjects, setRecentProjects] = useState([]);
  const [stats, setStats] = useState({
    totalProjects: 0,
    totalCollaborations: 0,
    linesOfCode: 0,
    hoursSpent: 0
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Simulate loading data
    const loadDashboardData = async () => {
      try {
        // This would be replaced with actual API calls
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        setRecentProjects([
          {
            id: 1,
            name: 'React Todo App',
            language: 'JavaScript',
            lastModified: new Date().toISOString(),
            collaborators: ['Alice', 'Bob'],
            isPrivate: false
          },
          {
            id: 2,
            name: 'Spring Boot API',
            language: 'Java',
            lastModified: new Date(Date.now() - 86400000).toISOString(),
            collaborators: ['Charlie'],
            isPrivate: true
          },
          {
            id: 3,
            name: 'Python Data Analysis',
            language: 'Python',
            lastModified: new Date(Date.now() - 172800000).toISOString(),
            collaborators: [],
            isPrivate: false
          }
        ]);
        
        setStats({
          totalProjects: 12,
          totalCollaborations: 8,
          linesOfCode: 15420,
          hoursSpent: 67
        });
      } catch (error) {
        console.error('Failed to load dashboard data:', error);
      } finally {
        setLoading(false);
      }
    };

    loadDashboardData();
  }, []);

  const getLanguageColor = (language) => {
    const colors = {
      JavaScript: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-200',
      Java: 'bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-200',
      Python: 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200',
      TypeScript: 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200',
      default: 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-200'
    };
    return colors[language] || colors.default;
  };

  if (loading) {
    return <LoadingSpinner.Page message="Loading your dashboard..." />;
  }

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-gray-900">
      {/* Header */}
      <header className="bg-white dark:bg-gray-800 shadow-sm border-b border-gray-200 dark:border-gray-700">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center py-4">
            <div className="flex items-center">
              <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
                DevCircle
              </h1>
            </div>
            
            <div className="flex items-center space-x-4">
              <Button variant="outline" size="sm">
                <Search className="h-4 w-4 mr-2" />
                Search
              </Button>
              
              <Button variant="outline" size="sm">
                <Settings className="h-4 w-4 mr-2" />
                Settings
              </Button>
              
              <Button 
                variant="outline" 
                size="sm"
                onClick={logout}
              >
                <LogOut className="h-4 w-4 mr-2" />
                Logout
              </Button>
              
              <div className="flex items-center space-x-2">
                <div className="h-8 w-8 bg-primary-600 rounded-full flex items-center justify-center">
                  <span className="text-white text-sm font-medium">
                    {user?.firstName?.charAt(0)}{user?.lastName?.charAt(0)}
                  </span>
                </div>
                <div>
                  <p className="text-sm font-medium text-gray-900 dark:text-white">
                    {user?.firstName} {user?.lastName}
                  </p>
                  <p className="text-xs text-gray-500 dark:text-gray-400">
                    @{user?.username}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Welcome Section */}
        <div className="mb-8">
          <h2 className="text-3xl font-bold text-gray-900 dark:text-white">
            Welcome back, {user?.firstName}!
          </h2>
          <p className="mt-2 text-gray-600 dark:text-gray-400">
            Here's what's happening with your projects today.
          </p>
        </div>

        {/* Stats Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card>
            <Card.Content className="p-6">
              <div className="flex items-center">
                <div className="p-2 bg-blue-100 dark:bg-blue-900 rounded-md">
                  <FolderOpen className="h-6 w-6 text-blue-600 dark:text-blue-400" />
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600 dark:text-gray-400">
                    Total Projects
                  </p>
                  <p className="text-2xl font-bold text-gray-900 dark:text-white">
                    {stats.totalProjects}
                  </p>
                </div>
              </div>
            </Card.Content>
          </Card>

          <Card>
            <Card.Content className="p-6">
              <div className="flex items-center">
                <div className="p-2 bg-green-100 dark:bg-green-900 rounded-md">
                  <Users className="h-6 w-6 text-green-600 dark:text-green-400" />
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600 dark:text-gray-400">
                    Collaborations
                  </p>
                  <p className="text-2xl font-bold text-gray-900 dark:text-white">
                    {stats.totalCollaborations}
                  </p>
                </div>
              </div>
            </Card.Content>
          </Card>

          <Card>
            <Card.Content className="p-6">
              <div className="flex items-center">
                <div className="p-2 bg-purple-100 dark:bg-purple-900 rounded-md">
                  <Code className="h-6 w-6 text-purple-600 dark:text-purple-400" />
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600 dark:text-gray-400">
                    Lines of Code
                  </p>
                  <p className="text-2xl font-bold text-gray-900 dark:text-white">
                    {stats.linesOfCode.toLocaleString()}
                  </p>
                </div>
              </div>
            </Card.Content>
          </Card>

          <Card>
            <Card.Content className="p-6">
              <div className="flex items-center">
                <div className="p-2 bg-orange-100 dark:bg-orange-900 rounded-md">
                  <Clock className="h-6 w-6 text-orange-600 dark:text-orange-400" />
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600 dark:text-gray-400">
                    Hours Spent
                  </p>
                  <p className="text-2xl font-bold text-gray-900 dark:text-white">
                    {stats.hoursSpent}
                  </p>
                </div>
              </div>
            </Card.Content>
          </Card>
        </div>

        {/* Recent Projects */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2">
            <Card>
              <Card.Header>
                <div className="flex items-center justify-between">
                  <Card.Title>Recent Projects</Card.Title>
                  <Button>
                    <Plus className="h-4 w-4 mr-2" />
                    New Project
                  </Button>
                </div>
                <Card.Description>
                  Your most recently modified projects
                </Card.Description>
              </Card.Header>
              <Card.Content>
                <div className="space-y-4">
                  {recentProjects.map((project) => (
                    <div 
                      key={project.id}
                      className="flex items-center justify-between p-4 border border-gray-200 dark:border-gray-700 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 cursor-pointer transition-colors"
                    >
                      <div className="flex items-center space-x-4">
                        <div className="p-2 bg-gray-100 dark:bg-gray-700 rounded-md">
                          <Code className="h-5 w-5 text-gray-600 dark:text-gray-400" />
                        </div>
                        <div>
                          <h3 className="font-medium text-gray-900 dark:text-white">
                            {project.name}
                          </h3>
                          <div className="flex items-center space-x-2 mt-1">
                            <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${getLanguageColor(project.language)}`}>
                              {project.language}
                            </span>
                            {project.isPrivate && (
                              <span className="text-xs text-gray-500 dark:text-gray-400">
                                Private
                              </span>
                            )}
                          </div>
                        </div>
                      </div>
                      
                      <div className="text-right">
                        <p className="text-sm text-gray-600 dark:text-gray-400">
                          {formatDateTime(project.lastModified)}
                        </p>
                        {project.collaborators.length > 0 && (
                          <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
                            {project.collaborators.length} collaborator{project.collaborators.length !== 1 ? 's' : ''}
                          </p>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              </Card.Content>
            </Card>
          </div>

          {/* Quick Actions */}
          <div>
            <Card>
              <Card.Header>
                <Card.Title>Quick Actions</Card.Title>
                <Card.Description>
                  Get started with something new
                </Card.Description>
              </Card.Header>
              <Card.Content>
                <div className="space-y-3">
                  <Button className="w-full justify-start" variant="outline">
                    <Plus className="h-4 w-4 mr-2" />
                    Create New Project
                  </Button>
                  <Button className="w-full justify-start" variant="outline">
                    <Users className="h-4 w-4 mr-2" />
                    Join Collaboration
                  </Button>
                  <Button className="w-full justify-start" variant="outline">
                    <FolderOpen className="h-4 w-4 mr-2" />
                    Browse Templates
                  </Button>
                  <Button className="w-full justify-start" variant="outline">
                    <Star className="h-4 w-4 mr-2" />
                    Explore Featured
                  </Button>
                </div>
              </Card.Content>
            </Card>

            {/* Recent Activity */}
            <Card className="mt-6">
              <Card.Header>
                <Card.Title>Recent Activity</Card.Title>
              </Card.Header>
              <Card.Content>
                <div className="space-y-3">
                  <div className="text-sm">
                    <p className="text-gray-900 dark:text-white font-medium">
                      Updated React Todo App
                    </p>
                    <p className="text-gray-500 dark:text-gray-400">
                      2 hours ago
                    </p>
                  </div>
                  <div className="text-sm">
                    <p className="text-gray-900 dark:text-white font-medium">
                      Joined Spring Boot API
                    </p>
                    <p className="text-gray-500 dark:text-gray-400">
                      1 day ago
                    </p>
                  </div>
                  <div className="text-sm">
                    <p className="text-gray-900 dark:text-white font-medium">
                      Created Python Data Analysis
                    </p>
                    <p className="text-gray-500 dark:text-gray-400">
                      2 days ago
                    </p>
                  </div>
                </div>
              </Card.Content>
            </Card>
          </div>
        </div>
      </main>
    </div>
  );
};

export default Dashboard;