import { useState, useEffect } from 'react';
import { Button } from '@/components/ui/button';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { useParams } from 'react-router-dom';
import axios from 'axios';

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

interface QnA {
  id: number;
  question: string;
  answer?: string;
  questionerName: string;
  responderName?: string;
  isAnswered: boolean;
  helpfulCount: number;
  unhelpfulCount: number;
  createdAt: string;
  answeredDate?: string;
}

export default function ProductQnA() {
  const { productId } = useParams<{ productId: string }>();
  const [qnas, setQnas] = useState<QnA[]>([]);
  const [loading, setLoading] = useState(false);
  const [newQuestion, setNewQuestion] = useState('');
  const [filter, setFilter] = useState<'all' | 'answered'>('all');

  useEffect(() => {
    fetchQnAs();
  }, [productId, filter]);

  const fetchQnAs = async () => {
    setLoading(true);
    try {
      const endpoint =
        filter === 'answered'
          ? `${API_BASE_URL}/questions/product/${productId}/answered`
          : `${API_BASE_URL}/questions/product/${productId}`;
      const response = await axios.get(endpoint);
      setQnas(response.data.data || []);
    } catch (error) {
      console.error('Error fetching Q&As:', error);
      alert('Failed to load questions');
    }
    setLoading(false);
  };

  const handleAskQuestion = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await axios.post(`${API_BASE_URL}/questions/${productId}`, {
        question: newQuestion,
      });
      setNewQuestion('');
      alert('Question posted successfully!');
      fetchQnAs();
    } catch (error) {
      console.error('Error posting question:', error);
      alert('Failed to post question');
    }
  };

  const handleMarkHelpful = async (qnaId: number) => {
    try {
      await axios.post(`${API_BASE_URL}/questions/${qnaId}/mark-helpful`);
      fetchQnAs();
    } catch (error) {
      console.error('Error marking helpful:', error);
      alert('Failed to mark as helpful');
    }
  };

  const handleMarkUnhelpful = async (qnaId: number) => {
    try {
      await axios.post(`${API_BASE_URL}/questions/${qnaId}/mark-unhelpful`);
      fetchQnAs();
    } catch (error) {
      console.error('Error marking unhelpful:', error);
      alert('Failed to mark as unhelpful');
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Product Questions & Answers</h1>
        <p className="text-gray-600">
          Ask questions and see answers from other customers
        </p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Ask a Question</CardTitle>
          <CardDescription>
            Have a question about this product? Let us know!
          </CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleAskQuestion} className="space-y-4">
            <div>
              <Label htmlFor="question">Your Question</Label>
              <Textarea
                id="question"
                placeholder="Type your question here..."
                value={newQuestion}
                onChange={(e) => setNewQuestion(e.target.value)}
                required
                className="min-h-24"
              />
            </div>
            <Button type="submit">Post Question</Button>
          </form>
        </CardContent>
      </Card>

      <div className="flex gap-4">
        <Button
          variant={filter === 'all' ? 'default' : 'outline'}
          onClick={() => setFilter('all')}
        >
          All Questions
        </Button>
        <Button
          variant={filter === 'answered' ? 'default' : 'outline'}
          onClick={() => setFilter('answered')}
        >
          Answered Questions
        </Button>
      </div>

      {loading ? (
        <div className="text-center py-8">Loading...</div>
      ) : qnas.length === 0 ? (
        <Card>
          <CardContent className="pt-6 text-center text-gray-500">
            No questions yet. Be the first to ask!
          </CardContent>
        </Card>
      ) : (
        <div className="space-y-4">
          {qnas.map((qna) => (
            <Card key={qna.id}>
              <CardContent className="pt-6">
                <div className="space-y-3">
                  <div className="flex justify-between items-start">
                    <div className="flex-1">
                      <p className="font-semibold text-lg">{qna.question}</p>
                      <p className="text-sm text-gray-600 mt-1">
                        by{' '}
                        <span className="font-medium">
                          {qna.questionerName}
                        </span>
                      </p>
                    </div>
                    {qna.isAnswered && (
                      <Badge variant="default" className="bg-green-600">
                        Answered
                      </Badge>
                    )}
                  </div>

                  {qna.isAnswered && qna.answer && (
                    <div className="bg-blue-50 border-l-4 border-blue-500 p-4 mt-4">
                      <p className="text-sm font-semibold text-blue-900 mb-2">
                        Answer from {qna.responderName}
                      </p>
                      <p className="text-blue-800">{qna.answer}</p>
                      <p className="text-xs text-blue-600 mt-2">
                        {qna.answeredDate &&
                          new Date(qna.answeredDate).toLocaleDateString()}
                      </p>
                    </div>
                  )}

                  <div className="flex gap-4 text-sm">
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={() => handleMarkHelpful(qna.id)}
                      className="text-gray-600"
                    >
                      👍 Helpful ({qna.helpfulCount})
                    </Button>
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={() => handleMarkUnhelpful(qna.id)}
                      className="text-gray-600"
                    >
                      👎 Not Helpful ({qna.unhelpfulCount})
                    </Button>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
