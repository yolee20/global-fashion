import {create} from 'zustand';
import AsyncStorage from '@react-native-async-storage/async-storage';
import {apiClient} from '../utils/apiClient';
import {ApiEndpoints} from '../config/api';

export interface User {
  id: number;
  email: string;
  name: string;
  avatarUrl?: string;
  phone?: string;
  country: string;
  language: string;
  bodyType?: string;
  skinTone?: string;
  stylePreferences?: string;
  points: number;
  vipLevel: number;
}

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, name?: string) => Promise<void>;
  logout: () => Promise<void>;
  loadStoredAuth: () => Promise<void>;
  updateUser: (user: User) => void;
  fetchUserInfo: () => Promise<void>;
}

export const useAuthStore = create<AuthState>((set, get) => ({
  user: null,
  accessToken: null,
  refreshToken: null,
  isAuthenticated: false,
  isLoading: true,

  login: async (email: string, password: string) => {
    const result = await apiClient.post(ApiEndpoints.AUTH.LOGIN, {email, password});
    const {accessToken, refreshToken} = result;
    
    await AsyncStorage.setItem('accessToken', accessToken);
    await AsyncStorage.setItem('refreshToken', refreshToken);
    
    set({
      accessToken,
      refreshToken,
      isAuthenticated: true,
    });
    
    await get().fetchUserInfo();
  },

  register: async (email: string, password: string, name?: string) => {
    const result = await apiClient.post(ApiEndpoints.AUTH.REGISTER, {email, password, name});
    const {accessToken, refreshToken} = result;
    
    await AsyncStorage.setItem('accessToken', accessToken);
    await AsyncStorage.setItem('refreshToken', refreshToken);
    
    set({
      accessToken,
      refreshToken,
      isAuthenticated: true,
    });
    
    await get().fetchUserInfo();
  },

  logout: async () => {
    try {
      await apiClient.post(ApiEndpoints.AUTH.LOGOUT);
    } catch (e) {
      console.log('Logout API failed, clearing local storage anyway');
    }
    
    await AsyncStorage.removeItem('accessToken');
    await AsyncStorage.removeItem('refreshToken');
    set({
      user: null,
      accessToken: null,
      refreshToken: null,
      isAuthenticated: false,
    });
  },

  loadStoredAuth: async () => {
    try {
      const accessToken = await AsyncStorage.getItem('accessToken');
      const refreshToken = await AsyncStorage.getItem('refreshToken');

      if (accessToken && refreshToken) {
        set({
          accessToken,
          refreshToken,
          isAuthenticated: true,
        });
        
        try {
          await get().fetchUserInfo();
        } catch (e) {
          console.log('Failed to fetch user info, clearing auth');
          await get().logout();
        }
      }
    } catch (e) {
      console.log('Error loading stored auth:', e);
    } finally {
      set({isLoading: false});
    }
  },

  fetchUserInfo: async () => {
    try {
      const user = await apiClient.get<User>(ApiEndpoints.AUTH.USER_INFO);
      set({user});
    } catch (e) {
      console.log('Failed to fetch user info:', e);
      throw e;
    }
  },

  updateUser: (user: User) => {
    set({user});
  },
}));