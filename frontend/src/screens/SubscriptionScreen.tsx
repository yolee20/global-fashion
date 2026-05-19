import React, {useState, useEffect} from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
} from 'react-native';
import Icon from 'react-native-vector-icons/Ionicons';
import {apiClient} from '../utils/apiClient';
import {ApiEndpoints} from '../config/api';

export interface SubscriptionPlan {
  id: string;
  name: string;
  description: string;
  price: number;
  period: 'monthly' | 'yearly';
  currency: string;
  features: string[];
  stripePriceId: string;
}

export interface CurrentSubscription {
  id: string;
  planId: string;
  planName: string;
  status: 'active' | 'cancelled' | 'expired';
  startDate: string;
  endDate?: string;
  nextBillingDate?: string;
}

export interface PaymentHistory {
  id: string;
  amount: number;
  currency: string;
  status: 'success' | 'pending' | 'failed';
  createdAt: string;
  description: string;
}

export const SubscriptionScreen: React.FC = () => {
  const [isLoading, setIsLoading] = useState(true);
  const [plans, setPlans] = useState<SubscriptionPlan[]>([]);
  const [currentSubscription, setCurrentSubscription] = useState<CurrentSubscription | null>(null);
  const [paymentHistory, setPaymentHistory] = useState<PaymentHistory[]>([]);
  const [selectedPlan, setSelectedPlan] = useState<SubscriptionPlan | null>(null);
  const [showPaymentForm, setShowPaymentForm] = useState(false);
  const [isSubscribing, setIsSubscribing] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setIsLoading(true);
    try {
      const [plansData, subscriptionData, historyData] = await Promise.all([
        apiClient.get<SubscriptionPlan[]>(ApiEndpoints.SUBSCRIPTION.PLANS),
        apiClient.get<CurrentSubscription>(ApiEndpoints.SUBSCRIPTION.CURRENT),
        apiClient.get<PaymentHistory[]>(ApiEndpoints.SUBSCRIPTION.PAYMENT_HISTORY),
      ]);
      
      setPlans(plansData);
      setCurrentSubscription(subscriptionData);
      setPaymentHistory(historyData);
    } catch (e) {
      console.log('Failed to load subscription data');
    } finally {
      setIsLoading(false);
    }
  };

  const handleSubscribe = async (plan: SubscriptionPlan) => {
    setSelectedPlan(plan);
    setShowPaymentForm(true);
  };

  const handleConfirmPayment = async () => {
    if (!selectedPlan) return;

    setIsSubscribing(true);
    try {
      await apiClient.post(ApiEndpoints.SUBSCRIPTION.CREATE, {
        planId: selectedPlan.id,
        paymentMethod: 'stripe',
      });
      
      Alert.alert('Success', 'Subscription created successfully!');
      setShowPaymentForm(false);
      setSelectedPlan(null);
      await loadData();
    } catch (e) {
      Alert.alert('Error', 'Failed to create subscription');
    } finally {
      setIsSubscribing(false);
    }
  };

  const handleCancelSubscription = async () => {
    Alert.alert(
      'Cancel Subscription',
      'Are you sure you want to cancel your subscription?',
      [
        {text: 'Cancel', style: 'cancel'},
        {
          text: 'Confirm',
          style: 'destructive',
          onPress: async () => {
            try {
              await apiClient.put(ApiEndpoints.SUBSCRIPTION.CANCEL, {});
              Alert.alert('Success', 'Subscription cancelled successfully');
              await loadData();
            } catch (e) {
              Alert.alert('Error', 'Failed to cancel subscription');
            }
          },
        },
      ]
    );
  };

  const handleResumeSubscription = async () => {
    try {
      await apiClient.put(ApiEndpoints.SUBSCRIPTION.RESUME, {});
      Alert.alert('Success', 'Subscription resumed successfully');
      await loadData();
    } catch (e) {
      Alert.alert('Error', 'Failed to resume subscription');
    }
  };

  if (isLoading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#6366F1" />
      </View>
    );
  }

  if (showPaymentForm && selectedPlan) {
    return (
      <ScrollView style={styles.container}>
        <View style={styles.header}>
          <TouchableOpacity style={styles.backButton} onPress={() => setShowPaymentForm(false)}>
            <Icon name="chevron-back" size={24} color="#1F2937" />
          </TouchableOpacity>
          <Text style={styles.title}>Confirm Subscription</Text>
          <View style={styles.placeholder} />
        </View>

        <View style={styles.paymentCard}>
          <Text style={styles.paymentTitle}>You're subscribing to</Text>
          <Text style={styles.planName}>{selectedPlan.name}</Text>
          <View style={styles.priceContainer}>
            <Text style={styles.price}>${selectedPlan.price}</Text>
            <Text style={styles.period}>/{selectedPlan.period}</Text>
          </View>

          <View style={styles.divider} />

          <View style={styles.paymentMethod}>
            <Icon name="credit-card" size={24} color="#6366F1" />
            <Text style={styles.paymentMethodText}>Stripe Payment</Text>
          </View>

          <TouchableOpacity
            style={styles.confirmButton}
            onPress={handleConfirmPayment}
            disabled={isSubscribing}>
            {isSubscribing ? (
              <ActivityIndicator size="small" color="#FFFFFF" />
            ) : (
              <Text style={styles.confirmButtonText}>Confirm Payment</Text>
            )}
          </TouchableOpacity>

          <Text style={styles.termsText}>
            By subscribing, you agree to our Terms of Service and Privacy Policy
          </Text>
        </View>
      </ScrollView>
    );
  }

  return (
    <ScrollView style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.title}>Subscription</Text>
        <Text style={styles.subtitle}>Manage your subscription plan</Text>
      </View>

      {currentSubscription && (
        <View style={styles.currentSubscriptionCard}>
          <View style={styles.currentSubscriptionHeader}>
            <Text style={styles.currentSubscriptionTitle}>Current Plan</Text>
            <View
              style={[
                styles.statusBadge,
                currentSubscription.status === 'active'
                  ? styles.statusActive
                  : currentSubscription.status === 'cancelled'
                  ? styles.statusCancelled
                  : styles.statusExpired,
              ]}>
              <Text style={styles.statusBadgeText}>
                {currentSubscription.status.toUpperCase()}
              </Text>
            </View>
          </View>

          <Text style={styles.currentPlanName}>{currentSubscription.planName}</Text>

          <View style={styles.subscriptionDetails}>
            <View style={styles.detailItem}>
              <Icon name="calendar" size={16} color="#6B7280" />
              <Text style={styles.detailText}>Started: {currentSubscription.startDate}</Text>
            </View>
            {currentSubscription.nextBillingDate && (
              <View style={styles.detailItem}>
                <Icon name="clock" size={16} color="#6B7280" />
                <Text style={styles.detailText}>
                  Next Billing: {currentSubscription.nextBillingDate}
                </Text>
              </View>
            )}
          </View>

          <View style={styles.subscriptionActions}>
            {currentSubscription.status === 'active' && (
              <TouchableOpacity
                style={styles.cancelButton}
                onPress={handleCancelSubscription}>
                <Text style={styles.cancelButtonText}>Cancel Subscription</Text>
              </TouchableOpacity>
            )}
            {(currentSubscription.status === 'cancelled' ||
              currentSubscription.status === 'expired') && (
              <TouchableOpacity
                style={styles.resumeButton}
                onPress={handleResumeSubscription}>
                <Text style={styles.resumeButtonText}>Resume Subscription</Text>
              </TouchableOpacity>
            )}
          </View>
        </View>
      )}

      <Text style={styles.sectionTitle}>Available Plans</Text>
      <View style={styles.plansContainer}>
        {plans.map(plan => (
          <TouchableOpacity
            key={plan.id}
            style={[
              styles.planCard,
              currentSubscription?.planId === plan.id && styles.planCardCurrent,
            ]}
            onPress={() => currentSubscription?.planId !== plan.id && handleSubscribe(plan)}>
            {currentSubscription?.planId === plan.id && (
              <View style={styles.currentBadge}>
                <Text style={styles.currentBadgeText}>CURRENT PLAN</Text>
              </View>
            )}

            <Text style={styles.planName}>{plan.name}</Text>
            <Text style={styles.planDescription}>{plan.description}</Text>

            <View style={styles.priceContainer}>
              <Text style={styles.price}>${plan.price}</Text>
              <Text style={styles.period}>/{plan.period}</Text>
            </View>

            <View style={styles.features}>
              {plan.features.map((feature, index) => (
                <View key={index} style={styles.featureItem}>
                  <Icon name="check-circle" size={16} color="#10B981" />
                  <Text style={styles.featureText}>{feature}</Text>
                </View>
              ))}
            </View>

            <TouchableOpacity
              style={[
                styles.subscribeButton,
                currentSubscription?.planId === plan.id && styles.subscribeButtonCurrent,
              ]}
              disabled={currentSubscription?.planId === plan.id}>
              <Text
                style={[
                  styles.subscribeButtonText,
                  currentSubscription?.planId === plan.id &&
                    styles.subscribeButtonTextCurrent,
                ]}>
                {currentSubscription?.planId === plan.id ? 'Current Plan' : 'Subscribe'}
              </Text>
            </TouchableOpacity>
          </TouchableOpacity>
        ))}
      </View>

      <Text style={styles.sectionTitle}>Payment History</Text>
      {paymentHistory.length === 0 ? (
        <View style={styles.emptyState}>
          <Icon name="receipt-outline" size={64} color="#D1D5DB" />
          <Text style={styles.emptyText}>No payment history</Text>
        </View>
      ) : (
        <View style={styles.historyList}>
          {paymentHistory.map(item => (
            <View key={item.id} style={styles.historyCard}>
              <View style={styles.historyLeft}>
                <Text style={styles.historyDescription}>{item.description}</Text>
                <Text style={styles.historyDate}>{item.createdAt}</Text>
              </View>
              <View
                style={[
                  styles.historyStatus,
                  item.status === 'success'
                    ? styles.statusSuccess
                    : item.status === 'pending'
                    ? styles.statusPending
                    : styles.statusFailed,
                ]}>
                <Text style={styles.historyAmount}>
                  ${item.amount} {item.currency}
                </Text>
                <Text style={styles.historyStatusText}>{item.status}</Text>
              </View>
            </View>
          ))}
        </View>
      )}
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F9FAFB',
  },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  header: {
    padding: 20,
    paddingTop: 60,
    backgroundColor: '#FFFFFF',
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  backButton: {
    padding: 8,
  },
  title: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#1F2937',
    flex: 1,
  },
  placeholder: {
    width: 40,
  },
  subtitle: {
    fontSize: 14,
    color: '#6B7280',
    marginTop: 4,
    paddingHorizontal: 20,
    backgroundColor: '#FFFFFF',
    paddingBottom: 12,
  },
  currentSubscriptionCard: {
    margin: 20,
    padding: 24,
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
  },
  currentSubscriptionHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16,
  },
  currentSubscriptionTitle: {
    fontSize: 14,
    color: '#6B7280',
    fontWeight: '500',
  },
  statusBadge: {
    paddingHorizontal: 12,
    paddingVertical: 4,
    borderRadius: 20,
  },
  statusActive: {
    backgroundColor: '#ECFDF5',
  },
  statusCancelled: {
    backgroundColor: '#FEF3C7',
  },
  statusExpired: {
    backgroundColor: '#FEE2E2',
  },
  statusBadgeText: {
    fontSize: 12,
    fontWeight: '600',
  },
  currentPlanName: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#1F2937',
    marginBottom: 16,
  },
  subscriptionDetails: {
    gap: 12,
    marginBottom: 20,
  },
  detailItem: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  detailText: {
    fontSize: 14,
    color: '#6B7280',
  },
  subscriptionActions: {
    flexDirection: 'row',
    gap: 12,
  },
  cancelButton: {
    flex: 1,
    padding: 14,
    backgroundColor: '#FEE2E2',
    borderRadius: 12,
    alignItems: 'center',
  },
  cancelButtonText: {
    color: '#DC2626',
    fontWeight: '600',
  },
  resumeButton: {
    flex: 1,
    padding: 14,
    backgroundColor: '#ECFDF5',
    borderRadius: 12,
    alignItems: 'center',
  },
  resumeButtonText: {
    color: '#059669',
    fontWeight: '600',
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: '600',
    color: '#1F2937',
    marginHorizontal: 20,
    marginTop: 20,
    marginBottom: 12,
  },
  plansContainer: {
    padding: 20,
    gap: 16,
  },
  planCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    padding: 24,
    borderWidth: 2,
    borderColor: '#E5E7EB',
    position: 'relative',
  },
  planCardCurrent: {
    borderColor: '#10B981',
  },
  currentBadge: {
    position: 'absolute',
    top: -12,
    left: '50%',
    transform: [{translateX: -50}],
    backgroundColor: '#10B981',
    paddingHorizontal: 16,
    paddingVertical: 6,
    borderRadius: 20,
  },
  currentBadgeText: {
    color: '#FFFFFF',
    fontSize: 10,
    fontWeight: 'bold',
  },
  planName: {
    fontSize: 20,
    fontWeight: '600',
    color: '#1F2937',
    textAlign: 'center',
  },
  planDescription: {
    fontSize: 14,
    color: '#6B7280',
    textAlign: 'center',
    marginTop: 4,
    marginBottom: 12,
  },
  priceContainer: {
    flexDirection: 'row',
    alignItems: 'baseline',
    justifyContent: 'center',
    marginBottom: 20,
  },
  price: {
    fontSize: 40,
    fontWeight: 'bold',
    color: '#1F2937',
  },
  period: {
    fontSize: 16,
    color: '#6B7280',
  },
  features: {
    gap: 12,
    marginBottom: 20,
  },
  featureItem: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  featureText: {
    fontSize: 14,
    color: '#4B5563',
  },
  subscribeButton: {
    backgroundColor: '#6366F1',
    padding: 16,
    borderRadius: 12,
    alignItems: 'center',
  },
  subscribeButtonCurrent: {
    backgroundColor: '#E5E7EB',
  },
  subscribeButtonText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '600',
  },
  subscribeButtonTextCurrent: {
    color: '#9CA3AF',
  },
  emptyState: {
    alignItems: 'center',
    padding: 40,
  },
  emptyText: {
    color: '#9CA3AF',
    marginTop: 16,
    fontSize: 16,
  },
  historyList: {
    padding: 20,
    gap: 12,
  },
  historyCard: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: '#FFFFFF',
    padding: 16,
    borderRadius: 12,
  },
  historyLeft: {
    flex: 1,
  },
  historyDescription: {
    fontSize: 16,
    fontWeight: '500',
    color: '#1F2937',
  },
  historyDate: {
    fontSize: 12,
    color: '#6B7280',
    marginTop: 4,
  },
  historyStatus: {
    alignItems: 'flex-end',
    gap: 4,
  },
  statusSuccess: {
    backgroundColor: '#ECFDF5',
    padding: 8,
    borderRadius: 8,
  },
  statusPending: {
    backgroundColor: '#FEF3C7',
    padding: 8,
    borderRadius: 8,
  },
  statusFailed: {
    backgroundColor: '#FEE2E2',
    padding: 8,
    borderRadius: 8,
  },
  historyAmount: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1F2937',
  },
  historyStatusText: {
    fontSize: 12,
  },
  paymentCard: {
    margin: 20,
    padding: 24,
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
  },
  paymentTitle: {
    fontSize: 14,
    color: '#6B7280',
    textAlign: 'center',
    marginBottom: 8,
  },
  paymentMethod: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyConten: 'center',
    gap: 8,
    padding: 16,
    backgroundColor: '#F9FAFB',
    borderRadius: 12,
    marginBottom: 20,
  },
  paymentMethodText: {
    fontSize: 16,
    color: '#1F2937',
    fontWeight: '500',
  },
  confirmButton: {
    backgroundColor: '#6366F1',
    padding: 16,
    borderRadius: 12,
    alignItems: 'center',
    marginBottom: 16,
  },
  confirmButtonText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '600',
  },
  termsText: {
    fontSize: 12,
    color: '#9CA3AF',
    textAlign: 'center',
  },
});